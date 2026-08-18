(ns type-hints-bench
  (:import
   [java.util ArrayList Comparator PriorityQueue SplittableRandom]))

(set! *warn-on-reflection* true)

;; Объекты предметной области
(deftype Edge
  [^long to
   ^double weight])

(deftype QueueEntry
  [^long node
   ^double distance])

(def ^Comparator queue-comparator
  (reify Comparator
    (compare [_ a b]
      (let [^QueueEntry qa a
            ^QueueEntry qb b
            by-distance
            (Double/compare
             (.-distance qa)
             (.-distance qb))]
        (if (zero? by-distance)
          (Long/compare
           (.-node qa)
           (.-node qb))
          by-distance)))))

(defn make-graph
  "Создаёт ориентированный граф.
   Цепочка u -> u+1 гарантирует существование пути."
  ^ArrayList
  [^long node-count ^long edges-per-node ^long seed]
  (let [^ArrayList graph (ArrayList. (int node-count))
        ^SplittableRandom rng (SplittableRandom. seed)]

    ;; Для каждой вершины — отдельный ArrayList рёбер.
    (dotimes [_ node-count]
      (.add graph (ArrayList. (int (inc edges-per-node)))))

    (dotimes [u node-count]
      (let [^ArrayList edges (.get graph u)]

        ;; Гарантируем связный путь до последней вершины.
        (when (< u (dec node-count))
          (.add edges
                (Edge. (long (inc u))
                       (+ 0.01 (.nextDouble rng)))))

        ;; Случайные дополнительные рёбра.
        (dotimes [_ edges-per-node]
          (let [v (.nextInt rng (int node-count))
                weight (+ 0.01 (* 10.0 (.nextDouble rng)))]
            (.add edges (Edge. (long v) weight))))))

    graph))

;; ---------------------------------------------------------------------------
;; Версия БЕЗ type hints
;; ---------------------------------------------------------------------------

(defn shortest-path-unhinted
  [graph source target]
  (let [node-count (.size graph)
        distances (double-array node-count Double/POSITIVE_INFINITY)
        visited (boolean-array node-count)
        queue (PriorityQueue. 64 queue-comparator)]

    (aset-double distances (int source) 0.0)
    (.add queue (QueueEntry. (long source) 0.0))

    (loop []
      (if (.isEmpty queue)
        Double/POSITIVE_INFINITY

        (let [entry (.poll queue)
              u (.-node entry)
              current-distance (.-distance entry)
              ui (int u)]

          (if (aget visited ui)
            (recur)

            (do
              (aset-boolean visited ui true)

              (if (== u (long target))
                current-distance

                (do
                  (let [edges (.get graph ui)
                        edge-count (.size edges)]

                    (loop [i 0]
                      (when (< i edge-count)
                        (let [edge (.get edges i)
                              v (.-to edge)
                              vi (int v)
                              candidate (+ current-distance
                                           (.-weight edge))]

                          (when (< candidate
                                   (aget distances vi))
                            (aset-double distances vi candidate)
                            (.add queue
                                  (QueueEntry. (long v)
                                               (double candidate))))

                          (recur (inc i))))))

                  (recur))))))))))

;; ---------------------------------------------------------------------------
;; Та же версия С type hints
;; ---------------------------------------------------------------------------

(defn shortest-path-hinted
  ^double
  [^ArrayList graph ^long source ^long target]
  (let [node-count (.size graph)

        ^doubles distances
        (double-array node-count Double/POSITIVE_INFINITY)

        ^booleans visited
        (boolean-array node-count)

        ^PriorityQueue queue
        (PriorityQueue. 64 queue-comparator)]

    (aset-double distances (int source) 0.0)
    (.add queue (QueueEntry. source 0.0))

    (loop []
      (if (.isEmpty queue)
        Double/POSITIVE_INFINITY

        (let [^QueueEntry entry (.poll queue)
              u (.-node entry)
              current-distance (.-distance entry)
              ui (int u)]

          (if (aget visited ui)
            (recur)

            (do
              (aset-boolean visited ui true)

              (if (== u target)
                current-distance

                (do
                  (let [^ArrayList edges (.get graph ui)
                        edge-count (.size edges)]

                    (loop [i 0]
                      (when (< i edge-count)
                        (let [^Edge edge (.get edges (int i))
                              v (.-to edge)
                              candidate (+ current-distance
                                           (.-weight edge))]

                          (when (< candidate
                                   (aget distances (int v)))
                            (aset-double distances
                                         (int v)
                                         candidate)
                            (.add queue
                                  (QueueEntry. v candidate)))

                          (recur (unchecked-inc i))))))

                  (recur))))))))))

;; ---------------------------------------------------------------------------
;; Минимальный автономный benchmark harness
;; ---------------------------------------------------------------------------

(defn percentile
  ^double
  [sorted-values ^double fraction]
  (let [n (count sorted-values)
        index (min (dec n)
                   (int (Math/floor (* fraction n))))]
    (double (nth sorted-values index))))

(defn benchmark
  [label f warmup-count sample-count calls-per-sample]
  ;; Прогрев JIT.
  (dotimes [_ warmup-count]
    (f))

  (let [{:keys [times checksum]}
        (loop [sample 0
               times []
               checksum 0.0]
          (if (== sample sample-count)
            {:times (sort times)
             :checksum checksum}

            (let [started (System/nanoTime)
                  result
                  (loop [call 0
                         sum 0.0]
                    (if (== call calls-per-sample)
                      sum
                      (recur (inc call)
                             (+ sum (double (f))))))
                  elapsed (/ (double
                              (- (System/nanoTime) started))
                             calls-per-sample)]

              (recur (inc sample)
                     (conj times elapsed)
                     (+ checksum result)))))]

    (printf "%-14s min=%8.3f ms  median=%8.3f ms  p95=%8.3f ms  checksum=%.3f%n"
            label
            (/ (double (first times)) 1e6)
            (/ (percentile times 0.50) 1e6)
            (/ (percentile times 0.95) 1e6)
            checksum)))

(defn -main
  [& args]
  (let [node-count (Long/parseLong (or (first args) "5000"))
        degree (Long/parseLong (or (second args) "8"))
        graph (make-graph node-count degree 123456789)
        source 0
        target (dec node-count)

        expected (shortest-path-hinted graph source target)
        actual (shortest-path-unhinted graph source target)]

    (println "nodes:" node-count
             "random edges/node:" degree)
    (println "hinted result:  " expected)
    (println "unhinted result:" actual)

    (when (> (Math/abs (- expected actual)) 1e-9)
      (throw (ex-info "Implementations returned different results"
                      {:hinted expected
                       :unhinted actual})))

    (println "\nBenchmark:")
    (benchmark "unhinted"
               #(shortest-path-unhinted graph source target)
               10 20 3)

    (benchmark "hinted"
               #(shortest-path-hinted graph source target)
               10 20 3)))

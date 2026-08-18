(require '[babashka.pods :as pods])

(pods/load-pod 'org.babashka/fswatcher "0.0.7")

(require '[pod.babashka.fswatcher :as fw])

(fw/watch
  "."
  (fn [event]
    (prn event))
  {:delay-ms 200 :recursive true})

(println "Watching...")
@(promise)

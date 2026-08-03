
(defn func-name
  [a]
  (print a))


# (defn main
#   [& args]
#   (pp args) # pretty-prints the args tuple
#   (print (length args))
#   (func-name (get args 1)))

# (pp (tuple/type '(1)))

(pp {:name "gavr" :age 42})

(def x 42)
(if (< x 42)
  (pp "sas")
  (pp "qwf"))


(defn make-recipe
  "Create some kind of cake recipe..."
  [args]
  (def dry [(args :flour) (args :sugar) (args :baking-soda)])
  (def wet [(args :water) (args :eggs) (args :vanilla-extract)])
  {:name "underspecified-cake" :wet wet :dry dry})

# Call with an argument struct
(pp (make-recipe
 {:flour 1
  :sugar 1
  :baking-soda 0.5
  :water 2
  :eggs 2
  :vanilla-extract 0.5}))

(ns hello-world.hello-world-test
  (:require [clojure.test :refer [deftest is testing]]
            [hello-world.hello-world :as sut])) ; system under test

(deftest a-test
  (testing "FIXME, I fail."
    (is (= 0 1))))

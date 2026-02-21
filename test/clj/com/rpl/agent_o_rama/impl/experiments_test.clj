(ns com.rpl.agent-o-rama.impl.experiments-test
  (:require [clojure.test :refer [deftest is testing]]
            [com.rpl.agent-o-rama.impl.experiments :as sut]))

(deftest test-process-evaluators-parallel
  (testing "process-evaluators-parallel executes in correct order and parallel"
    (let [eval-info-map {"eval1" {:data 1}
                         "eval2" {:data 2}
                         "eval3" {:data 3}}
          curr-evals #{"eval3"}
          eval-failures #{}

          log (volatile! [])

          initiate-fn (fn [eval-name em]
                        (vswap! log conj [:initiate eval-name])
                        {:inv-for eval-name})

          start-async-fn (fn [eval-name inv]
                           (vswap! log conj [:start-async eval-name])
                           {:future-for eval-name})

          process-result-fn (fn [eval-name fut]
                              (vswap! log conj [:process-result eval-name]))]

      (sut/process-evaluators-parallel
       eval-info-map
       curr-evals
       eval-failures
       initiate-fn
       start-async-fn
       process-result-fn)

      (let [log-vec @log
            initiates (filter #(= :initiate (first %)) log-vec)
            starts (filter #(= :start-async (first %)) log-vec)
            processes (filter #(= :process-result (first %)) log-vec)]

        (is (= 2 (count initiates)))
        (is (= 2 (count starts)))
        (is (= 2 (count processes)))

        ;; Verify "eval3" was skipped
        (is (not-any? #(= "eval3" (second %)) log-vec))

        ;; Verify all starts happened before any process
        (let [last-start-idx (reduce max (map #(.indexOf log-vec %) starts))
              first-process-idx (reduce min (map #(.indexOf log-vec %) processes))]
          (is (< last-start-idx first-process-idx) "All async tasks should start before processing results"))
        ))))

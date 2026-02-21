(ns com.rpl.agent-o-rama.impl.ui.handlers.http-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [com.rpl.agent-o-rama.impl.ui.handlers.http :as http]
   [com.rpl.agent-o-rama.impl.ui.handlers.common :as common]
   [com.rpl.agent-o-rama.impl.types :as aor-types]
   [com.rpl.agent-o-rama.impl.queries :as queries]
   [com.rpl.agent-o-rama.impl.datasets :as datasets])
  (:import [java.util UUID]))

(deftest handle-dataset-export-test
  (testing "handle-dataset-export throws on failure"
    (let [module-id "test-module"
          dataset-id (UUID/randomUUID)
          dataset-name "test-dataset"
          manager (Object.) ;; Mock manager
          mock-pstate (Object.) ;; Mock pstate
          req {:uri (format "/api/datasets/%s/%s/export" module-id dataset-id)
               :params {"snapshot" "main"}}]

      (with-redefs [common/get-manager (fn [mid]
                                         (is (= module-id mid))
                                         manager)
                    aor-types/underlying-objects (fn [mgr]
                                                   (is (= manager mgr))
                                                   {:datasets-pstate mock-pstate})
                    queries/get-dataset-properties (fn [pstate did]
                                                     (is (= mock-pstate pstate))
                                                     (is (= dataset-id did))
                                                     {:name dataset-name})
                    datasets/download-jsonl-examples-impl! (fn [mgr did snap out failure-cb]
                                                               (is (= manager mgr))
                                                               (is (= dataset-id did))
                                                               (is (= "main" snap))
                                                               ;; Simulate a failure
                                                               (failure-cb "example-1" (ex-info "Test failure" {})))]

        ;; Currently this should return a response (success), but with failures ignored.
        ;; I want it to throw an exception.

        (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Export failed with 1 errors"
                              (http/handle-dataset-export req)))))))

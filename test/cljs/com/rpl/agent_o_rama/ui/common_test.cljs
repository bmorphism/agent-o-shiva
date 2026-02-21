(ns com.rpl.agent-o-rama.ui.common-test
  (:require
   [cljs.test :refer-macros [deftest testing is]]
   [com.rpl.agent-o-rama.ui.common :as common]))

(deftest test-safe-parse-json
  (testing "valid json"
    (is (= {"a" 1} (common/safe-parse-json "{\"a\": 1}")))
    (is (= [1 2 3] (common/safe-parse-json "[1, 2, 3]")))
    (is (= "string" (common/safe-parse-json "\"string\"")))
    (is (= 123 (common/safe-parse-json "123")))
    (is (= true (common/safe-parse-json "true")))
    (is (= nil (common/safe-parse-json "null"))))

  (testing "invalid json"
    (is (nil? (common/safe-parse-json "{")))
    (is (nil? (common/safe-parse-json "not json")))
    (is (nil? (common/safe-parse-json "")))
    (is (nil? (common/safe-parse-json nil)))))

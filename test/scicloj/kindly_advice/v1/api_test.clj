(ns scicloj.kindly-advice.v1.api-test
  (:require [clojure.test :refer [deftest is testing]]
            [scicloj.kindly-advice.v1.api :as api]
            [clojure.test :as t]
            [tablecloth.api :as tc]))

(defonce image
  (->  "https://upload.wikimedia.org/wikipedia/commons/2/2c/Clay-ss-2005.jpg"
       (java.net.URL.)
       (javax.imageio.ImageIO/read)))

(defn value->kind [value]
  (-> {:value value}
      api/advise
      :kind))

(deftest dummy-test)

(deftest default-predicates-test
  (is (= :kind/dataset (value->kind (tc/dataset {:x (range 3)}))))
  (is (= :kind/image (value->kind image)))
  (is (= :kind/emmy-viewers (value->kind
                             (with-meta [:div]
                               {:portal.viewer/reagent? true
                                :portal.viewer/default :emmy.portal/reagent}))))
  (is (= :kind/emmy-viewers (value->kind
                             (with-meta [:div]
                               {:portal.viewer/reagent? true
                                :portal.viewer/default :emmy.portal/mafs}))))
  (is (= :kind/test (value->kind #'dummy-test)))
  (is (= :kind/var (value->kind #'image)))
  (is (= :kind/map (value->kind {:x 9})))
  (is (= :kind/set (value->kind #{:x 9})))
  (is (= :kind/vector (value->kind [:x 9])))
  (is (= :kind/seq (value->kind '(:x 9)))))

(deftest nested-kinds-test
  (let [hiccup-vl-form
        ^{:kindly/kind :kind/hiccup}
        [:div {:class "basic-hiccup"} [:p "General paragraph text"]
         [:figure
          [:div
           ^{:kindly/kind :kind/vega-lite}
           {:encoding {:y    {:field "y" :type "quantitative"}
                       :size {:value 400}
                       :x    {:field "x" :type "quantitative"}}
            :mark     {:type "circle" :tooltip true}
            :data     {:values "x,y\n1,1\n2,-4\n3,9\n" :format {:type "csv"}}}]
          [:figcaption "Custom data visualization using nested Kindly forms"]]]
        advised-form (api/advise {:value hiccup-vl-form})]
    (is (and (map? advised-form) (= :kind/hiccup (:kind advised-form))))
    (let [vl-result (get-in advised-form [:value 3 1 1])]
      (is (and (map? vl-result) (= :kind/vega-lite (:kind vl-result)))))))

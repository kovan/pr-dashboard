(ns app.mutations
  (:require
    [com.fulcrologic.fulcro.mutations :as m :refer [defmutation]]
    [com.fulcrologic.fulcro.algorithms.merge :as merge]
    [com.fulcrologic.fulcro.components :as comp]
    [app.github.api :as api]))

;; ---------------------------------------------------------------------------
;; PR Loading
;; ---------------------------------------------------------------------------

(defmutation load-prs [{:keys [username]}]
  (action [{:keys [app state]}]
    (swap! state (fn [s]
                   (-> s
                       (assoc-in [:component/id :dashboard :dashboard/loading?] true)
                       (assoc-in [:component/id :dashboard :dashboard/error] nil)
                       (assoc-in [:component/id :dashboard :dashboard/username] username)
                       (assoc-in [:component/id :dashboard :dashboard/prs] []))))
    (-> (api/fetch-all-prs username)
        (.then (fn [{:keys [prs rate-limit total-count]}]
                 ;; Merge each PR into the normalized DB
                 (swap! state (fn [s]
                                (-> (reduce
                                      (fn [s pr]
                                        (let [id (:pr/id pr)]
                                          (-> s
                                              (assoc-in [:pr/id id] pr)
                                              (update-in [:component/id :dashboard :dashboard/prs]
                                                         conj [:pr/id id]))))
                                      s
                                      prs)
                                    (assoc-in [:component/id :dashboard :dashboard/loading?] false)
                                    (assoc-in [:component/id :dashboard :dashboard/total-count] total-count)
                                    (assoc-in [:component/id :dashboard :dashboard/rate-limit] rate-limit))))))
        (.catch (fn [err]
                  (js/console.error "Failed to load PRs:" err)
                  (swap! state (fn [s]
                                 (-> s
                                     (assoc-in [:component/id :dashboard :dashboard/loading?] false)
                                     (assoc-in [:component/id :dashboard :dashboard/error]
                                               (.-message err))))))))))

;; ---------------------------------------------------------------------------
;; Filters & Sort
;; ---------------------------------------------------------------------------

(defmutation set-filter [{:keys [filter-key value]}]
  (action [{:keys [state]}]
    (swap! state assoc-in [:component/id :dashboard :dashboard/filters filter-key] value)))

(defmutation set-sort [{:keys [sort-key]}]
  (action [{:keys [state]}]
    (swap! state assoc-in [:component/id :dashboard :dashboard/sort-by] sort-key)))

(defmutation toggle-dark-mode [_]
  (action [{:keys [state]}]
    (swap! state update-in [:component/id :nav :nav/dark-mode?] not)))

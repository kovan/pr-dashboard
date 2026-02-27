(ns app.mutations
  (:require
    [com.fulcrologic.fulcro.mutations :as m :refer [defmutation]]
    [com.fulcrologic.fulcro.algorithms.merge :as merge]
    [com.fulcrologic.fulcro.components :as comp]
    [app.github.api :as api]))

;; ---------------------------------------------------------------------------
;; Helpers
;; ---------------------------------------------------------------------------

(defn- merge-prs-into-state [s prs rate-limit total-count]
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
      (assoc-in [:component/id :dashboard :dashboard/rate-limit] rate-limit)))

(defn- set-loading-error [s err-msg]
  (-> s
      (assoc-in [:component/id :dashboard :dashboard/loading?] false)
      (assoc-in [:component/id :dashboard :dashboard/error] err-msg)))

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
                 (swap! state #(merge-prs-into-state % prs rate-limit total-count))))
        (.catch (fn [err]
                  (js/console.error "Failed to load PRs:" err)
                  (swap! state #(set-loading-error % (.-message err))))))))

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

;; ---------------------------------------------------------------------------
;; Auto-load authenticated user's PRs
;; ---------------------------------------------------------------------------

(defmutation auto-load-viewer-prs [_]
  (action [{:keys [state]}]
    (let [already-loaded? (get-in @state [:component/id :dashboard :dashboard/username])]
      (when-not already-loaded?
        (swap! state assoc-in [:component/id :dashboard :dashboard/loading?] true)
        (-> (api/fetch-viewer)
            (.then (fn [login]
                     (swap! state (fn [s]
                                    (-> s
                                        (assoc-in [:component/id :dashboard :dashboard/username] login)
                                        (assoc-in [:component/id :search :search/input] login))))
                     (api/fetch-all-prs login)))
            (.then (fn [{:keys [prs rate-limit total-count]}]
                     (swap! state #(merge-prs-into-state % prs rate-limit total-count))))
            (.catch (fn [err]
                      (js/console.error "Failed to auto-load PRs:" err)
                      (swap! state #(set-loading-error % (.-message err))))))))))

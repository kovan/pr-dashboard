(ns app.mutations
  (:require
    [com.fulcrologic.fulcro.mutations :as m :refer [defmutation]]
    [com.fulcrologic.fulcro.components :as comp]
    [app.application :refer [SPA]]
    [app.github.api :as api]))

;; ---------------------------------------------------------------------------
;; Simple state mutations (synchronous only)
;; ---------------------------------------------------------------------------

(defmutation set-dashboard-loading [{:keys [loading?]}]
  (action [{:keys [state]}]
    (swap! state assoc-in [:component/id :dashboard :dashboard/loading?] loading?)))

(defmutation set-dashboard-error [{:keys [message]}]
  (action [{:keys [state]}]
    (swap! state (fn [s]
                   (-> s
                       (assoc-in [:component/id :dashboard :dashboard/loading?] false)
                       (assoc-in [:component/id :dashboard :dashboard/error] message))))))

(defmutation set-dashboard-username [{:keys [username]}]
  (action [{:keys [state]}]
    (swap! state (fn [s]
                   (-> s
                       (assoc-in [:component/id :dashboard :dashboard/error] nil)
                       (assoc-in [:component/id :dashboard :dashboard/username] username)
                       (assoc-in [:component/id :dashboard :dashboard/prs] [])
                       (assoc-in [:component/id :search :search/input] username))))))

(defmutation merge-pr-page
  "Merge a page of PRs into the dashboard (progressive rendering)."
  [{:keys [prs rate-limit total-count]}]
  (action [{:keys [state]}]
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
                       (assoc-in [:component/id :dashboard :dashboard/total-count] total-count)
                       (assoc-in [:component/id :dashboard :dashboard/rate-limit] rate-limit))))))

(defmutation finish-loading [_]
  (action [{:keys [state]}]
    (swap! state assoc-in [:component/id :dashboard :dashboard/loading?] false)))

;; ---------------------------------------------------------------------------
;; Async helpers (called from component lifecycle, NOT from mutations)
;; ---------------------------------------------------------------------------

(defn- on-page-received
  "Callback for each page of PR results — merges into UI immediately."
  [{:keys [prs rate-limit total-count]}]
  (comp/transact! SPA [(merge-pr-page {:prs         prs
                                        :rate-limit  rate-limit
                                        :total-count total-count})]))

(defn load-prs-for-user!
  "Fetch and display PRs for the given username. Called from UI event handlers."
  [username]
  (comp/transact! SPA [(set-dashboard-loading {:loading? true})])
  (comp/transact! SPA [(set-dashboard-username {:username username})])
  (-> (api/fetch-all-prs username on-page-received)
      (.then (fn [_]
               (comp/transact! SPA [(finish-loading {})])))
      (.catch (fn [err]
                (js/console.error "Failed to load PRs:" err)
                (comp/transact! SPA [(set-dashboard-error {:message (.-message err)})])))))

(defn auto-load-viewer-prs!
  "Fetch authenticated user's login then load their PRs. Called from componentDidMount."
  []
  (comp/transact! SPA [(set-dashboard-loading {:loading? true})])
  (-> (api/fetch-viewer)
      (.then (fn [login]
               (comp/transact! SPA [(set-dashboard-username {:username login})])
               (api/fetch-all-prs login on-page-received)))
      (.then (fn [_]
               (comp/transact! SPA [(finish-loading {})])))
      (.catch (fn [err]
                (js/console.error "Failed to auto-load PRs:" err)
                (comp/transact! SPA [(set-dashboard-error {:message (.-message err)})])))))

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

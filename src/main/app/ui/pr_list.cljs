(ns app.ui.pr-list
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [app.ui.pr-card :as pr-card]))

;; ---------------------------------------------------------------------------
;; Filtering
;; ---------------------------------------------------------------------------

(defn- matches-state-filter? [pr state-filter]
  (case state-filter
    :all   true
    :draft (:pr/is-draft pr)
    (= (:pr/state pr) state-filter)))

(defn- matches-review-filter? [pr review-filter]
  (case review-filter
    :all true
    (= (:pr/review-decision pr) review-filter)))

(defn- matches-repo-filter? [pr repo-filter]
  (if (nil? repo-filter)
    true
    (= (:pr/repo pr) repo-filter)))

(defn- apply-filters [prs filters]
  (let [{:keys [state review repo]
         :or   {state :all review :all}} filters]
    (->> prs
         (filter #(matches-state-filter? % state))
         (filter #(matches-review-filter? % review))
         (filter #(matches-repo-filter? % repo)))))

;; ---------------------------------------------------------------------------
;; Sorting
;; ---------------------------------------------------------------------------

(defn- sort-prs [prs sort-key]
  (case sort-key
    :updated  (sort-by :pr/updated-at #(compare %2 %1) prs)
    :created  (sort-by :pr/created-at #(compare %2 %1) prs)
    :stalest  (sort-by (fn [pr] (or (:pr/days-stale pr) 0)) #(compare %2 %1) prs)
    :repo     (sort-by (juxt :pr/repo :pr/number) prs)
    :comments (sort-by (fn [pr] (or (:pr/comment-count pr) 0)) #(compare %2 %1) prs)
    ;; default
    (sort-by :pr/updated-at #(compare %2 %1) prs)))

;; ---------------------------------------------------------------------------
;; Component
;; ---------------------------------------------------------------------------

(defsc PRList [this {:keys [prs filters sort-by]}]
  {:query [:prs :filters :sort-by]}

  (let [filtered (apply-filters prs filters)
        sorted   (sort-prs filtered sort-by)
        ;; Group by repo for visual organization
        grouped  (group-by :pr/repo sorted)]
    (if (empty? sorted)
      (dom/div {:className "text-center py-12 text-gray-500 dark:text-gray-400"}
        (dom/p {:className "text-lg"} "No pull requests match your filters")
        (dom/p {:className "text-sm mt-1"} "Try adjusting your filter criteria"))

      (if (= sort-by :repo)
        ;; Grouped view by repo
        (dom/div {:className "space-y-6"}
          (for [[repo repo-prs] (sort-by key grouped)]
            (dom/div {:key repo}
              (dom/h3 {:className "text-sm font-semibold text-gray-600 dark:text-gray-400 mb-2 sticky top-0 bg-gray-50 dark:bg-gray-950 py-1"}
                repo
                (dom/span {:className "ml-2 text-xs font-normal text-gray-400"}
                  (str "(" (count repo-prs) ")")))
              (dom/div {:className "grid gap-3"}
                (map pr-card/ui-pr-card repo-prs)))))

        ;; Flat view
        (dom/div {:className "grid gap-3"}
          (map pr-card/ui-pr-card sorted))))))

(def ui-pr-list (comp/factory PRList))

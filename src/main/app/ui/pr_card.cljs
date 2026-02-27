(ns app.ui.pr-card
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [app.ui.badges :as badges]))

(defn- distinct-by [f coll]
  (vals (reduce (fn [m item] (assoc m (f item) item)) {} coll)))

(defsc PRCard [this {:pr/keys [id number title url state is-draft repo
                               ci-state review-decision mergeable
                               labels reviews review-requests
                               additions deletions changed-files
                               comment-count days-stale
                               base-branch head-branch]}]
  {:query [:pr/id :pr/number :pr/title :pr/url :pr/state :pr/is-draft
           :pr/repo :pr/repo-private
           :pr/ci-state :pr/review-decision :pr/mergeable
           :pr/labels :pr/reviews :pr/review-requests
           :pr/additions :pr/deletions :pr/changed-files
           :pr/comment-count :pr/days-stale
           :pr/created-at :pr/updated-at
           :pr/base-branch :pr/head-branch
           :pr/checks :pr/author :pr/author-avatar]
   :ident :pr/id}

  (dom/div {:className "group relative bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-800 rounded-lg p-4 hover:border-gray-300 dark:hover:border-gray-700 transition-colors"}

    ;; Top row: repo + state + staleness
    (dom/div {:className "flex items-center justify-between mb-2"}
      (dom/div {:className "flex items-center gap-2 min-w-0"}
        (dom/a {:href  (str "https://github.com/" repo)
                :target "_blank"
                :className "text-xs font-medium text-gray-500 dark:text-gray-400 hover:text-blue-500 dark:hover:text-blue-400 truncate"}
          repo)
        (dom/span {:className "text-gray-300 dark:text-gray-700"} "#")
        (dom/span {:className "text-xs text-gray-400"} (str number)))
      (dom/div {:className "flex items-center gap-2 shrink-0"}
        (badges/staleness-indicator days-stale)
        (badges/state-badge {:pr/state state :pr/is-draft is-draft})))

    ;; Title
    (dom/a {:href url :target "_blank" :rel "noopener"
            :className "block text-sm font-semibold text-gray-900 dark:text-gray-100 hover:text-blue-600 dark:hover:text-blue-400 mb-2 line-clamp-2"}
      title)

    ;; Branch info
    (when (and head-branch base-branch)
      (dom/div {:className "flex items-center gap-1 mb-3 text-xs text-gray-400 dark:text-gray-500"}
        (dom/code {:className "px-1.5 py-0.5 bg-gray-100 dark:bg-gray-800 rounded text-xs truncate max-w-[120px]"} head-branch)
        (dom/span {} "\u2192")
        (dom/code {:className "px-1.5 py-0.5 bg-gray-100 dark:bg-gray-800 rounded text-xs truncate max-w-[120px]"} base-branch)))

    ;; Status badges row
    (dom/div {:className "flex flex-wrap items-center gap-2 mb-3"}
      (badges/ci-badge ci-state)
      (badges/review-badge review-decision)
      (badges/mergeable-badge mergeable)
      ;; Labels
      (for [label labels]
        (dom/span {:key (:label/name label)}
          (badges/label-chip label))))

    ;; Bottom row: diff stats + comments + reviewers
    (dom/div {:className "flex items-center justify-between text-xs text-gray-500 dark:text-gray-400"}
      (badges/diff-stats {:pr/additions additions :pr/deletions deletions :pr/changed-files changed-files})
      (dom/div {:className "flex items-center gap-3"}
        (when (and comment-count (pos? comment-count))
          (dom/span {:className "flex items-center gap-1"}
            (dom/svg {:className "w-3.5 h-3.5" :fill "none" :viewBox "0 0 24 24" :stroke "currentColor" :strokeWidth "2"}
              (dom/path {:strokeLinecap "round" :strokeLinejoin "round"
                         :d "M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"}))
            (str comment-count)))
        (when (seq reviews)
          (dom/div {:className "flex -space-x-1"}
            (for [{:review/keys [author state]} (distinct-by :review/author reviews)]
              (dom/span {:key       (str author)
                         :className (str "inline-flex items-center justify-center w-5 h-5 rounded-full text-[10px] font-bold border border-white dark:border-gray-900 "
                                         (case state
                                           :approved          "bg-green-500 text-white"
                                           :changes_requested "bg-red-500 text-white"
                                           "bg-gray-400 text-white"))
                         :title     (str author " - " (when state (name state)))}
                (first (str author))))))))))

(def ui-pr-card (comp/factory PRCard {:keyfn :pr/id}))

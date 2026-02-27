(ns app.ui.dashboard
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [com.fulcrologic.fulcro.routing.dynamic-routing :as dr]
    [app.github.auth :as auth]
    [app.ui.search :as search]
    [app.ui.filters :as filters]
    [app.ui.stats :as stats]
    [app.ui.pr-list :as pr-list]
    [app.ui.pr-card :as pr-card]
    [app.mutations :as mutations]))

(defsc Dashboard [this {:dashboard/keys [prs loading? error username total-count
                                          filters sort-by rate-limit]
                         :keys          [search]}]
  {:query         [{:search (comp/get-query search/SearchBar)}
                   {:dashboard/prs (comp/get-query pr-card/PRCard)}
                   :dashboard/loading?
                   :dashboard/error
                   :dashboard/username
                   :dashboard/total-count
                   :dashboard/filters
                   :dashboard/sort-by
                   :dashboard/rate-limit]
   :ident         (fn [] [:component/id :dashboard])
   :initial-state {:search             {}
                   :dashboard/prs      []
                   :dashboard/loading?  false
                   :dashboard/error     nil
                   :dashboard/username  nil
                   :dashboard/total-count 0
                   :dashboard/filters   {:state :all :review :all :repo nil}
                   :dashboard/sort-by   :updated
                   :dashboard/rate-limit nil}
   :route-segment  ["dashboard"]
   :componentDidMount (fn [_this]
                        (when (auth/logged-in?)
                          (mutations/auto-load-viewer-prs!)))}

  (dom/div {:className "max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6 space-y-6"}

    ;; Header + search
    (dom/div {:className "flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4"}
      (dom/div {}
        (dom/h1 {:className "text-2xl font-bold text-gray-900 dark:text-gray-100"}
          (if username
            (str username "'s Pull Requests")
            "Pull Requests"))
        (when (and total-count (pos? total-count))
          (dom/p {:className "text-sm text-gray-500 dark:text-gray-400 mt-1"}
            (str total-count " open across all repos"))))
      (search/ui-search-bar search))

    ;; Error
    (when error
      (dom/div {:className "bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg p-4 text-sm text-red-700 dark:text-red-400"}
        (dom/span {:className "font-medium"} "Error: ")
        error))

    ;; Loading indicator (shown inline, doesn't block content)
    (when loading?
      (dom/div {:className "flex items-center gap-3 text-gray-500 dark:text-gray-400 py-2"}
        (dom/div {:className "w-4 h-4 border-2 border-gray-300 dark:border-gray-600 border-t-blue-600 rounded-full animate-spin"})
        (dom/span {:className "text-sm"}
          (if (seq prs)
            (str "Loading more... (" (count prs) " so far)")
            "Fetching pull requests..."))))

    ;; Dashboard content — show as soon as first page arrives
    (when (seq prs)
      (dom/div {:className "space-y-6"}

        ;; Stats
        (stats/ui-stats-bar {:prs prs})

        ;; Filters
        (filters/ui-filter-bar {:dashboard/filters filters
                                :dashboard/sort-by sort-by})

        ;; PR list
        (pr-list/ui-pr-list {:prs     prs
                              :filters filters
                              :sort-by sort-by})))

    ;; Empty state (after search, no results)
    (when (and (not loading?) username (empty? prs) (nil? error))
      (dom/div {:className "text-center py-12 text-gray-500 dark:text-gray-400"}
        (dom/p {:className "text-lg"} (str "No open PRs found for " username))
        (dom/p {:className "text-sm mt-1"} "Try a different username")))

    ;; Rate limit info
    (when rate-limit
      (dom/div {:className "text-xs text-gray-400 dark:text-gray-600 text-right"}
        (str "API: " (:remaining rate-limit) "/" (:limit rate-limit) " requests remaining")))))

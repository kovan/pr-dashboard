(ns app.ui.stats
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]))

(defn- stat-card [label value color-class]
  (dom/div {:className "bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-800 rounded-lg p-4"}
    (dom/div {:className (str "text-2xl font-bold " color-class)} (str value))
    (dom/div {:className "text-xs text-gray-500 dark:text-gray-400 mt-1"} label)))

(defsc StatsBar [this {:keys [prs]}]
  {:query [:prs]}

  (let [total          (count prs)
        open-count     (count (filter #(and (= (:pr/state %) :open) (not (:pr/is-draft %))) prs))
        draft-count    (count (filter :pr/is-draft prs))
        approved       (count (filter #(= (:pr/review-decision %) :approved) prs))
        changes-req    (count (filter #(= (:pr/review-decision %) :changes_requested) prs))
        ci-failing     (count (filter #(= (:pr/ci-state %) :failure) prs))
        conflicting    (count (filter #(= (:pr/mergeable %) :conflicting) prs))
        stale          (count (filter #(and (:pr/days-stale %) (> (:pr/days-stale %) 14)) prs))
        needs-attention (+ changes-req ci-failing conflicting)]
    (dom/div {:className "grid grid-cols-2 sm:grid-cols-4 lg:grid-cols-7 gap-3"}
      (stat-card "Open" open-count "text-green-600 dark:text-green-400")
      (stat-card "Draft" draft-count "text-gray-500")
      (stat-card "Approved" approved "text-green-600 dark:text-green-400")
      (stat-card "Changes" changes-req "text-red-600 dark:text-red-400")
      (stat-card "CI Failing" ci-failing "text-red-600 dark:text-red-400")
      (stat-card "Conflicts" conflicting "text-yellow-600 dark:text-yellow-400")
      (stat-card "Stale (>14d)" stale "text-yellow-600 dark:text-yellow-400"))))

(def ui-stats-bar (comp/factory StatsBar))

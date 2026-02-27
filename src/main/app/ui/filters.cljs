(ns app.ui.filters
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [app.mutations :as mutations]))

(def state-options
  [{:key :all    :label "All"}
   {:key :open   :label "Open"}
   {:key :merged :label "Merged"}
   {:key :closed :label "Closed"}
   {:key :draft  :label "Draft"}])

(def sort-options
  [{:key :updated  :label "Recently updated"}
   {:key :created  :label "Newest"}
   {:key :stalest  :label "Stalest"}
   {:key :repo     :label "Repository"}
   {:key :comments :label "Most comments"}])

(def review-options
  [{:key :all               :label "Any review"}
   {:key :approved          :label "Approved"}
   {:key :changes_requested :label "Changes requested"}
   {:key :review_required   :label "Review needed"}])

(defn- filter-pill [label active? on-click]
  (dom/button {:onClick   on-click
               :className (str "px-3 py-1 rounded-full text-xs font-medium transition-colors "
                               (if active?
                                 "bg-blue-600 text-white"
                                 "bg-gray-100 dark:bg-gray-800 text-gray-600 dark:text-gray-400 hover:bg-gray-200 dark:hover:bg-gray-700"))}
    label))

(defsc FilterBar [this {:dashboard/keys [filters sort-by]}]
  {:query         [:dashboard/filters :dashboard/sort-by]
   :ident         (fn [] [:component/id :dashboard])
   :initial-state {:dashboard/filters {:state :all :review :all :repo nil}
                   :dashboard/sort-by :updated}}

  (let [current-state  (or (get filters :state) :all)
        current-review (or (get filters :review) :all)
        current-repo   (get filters :repo)]
    (dom/div {:className "space-y-3"}

      ;; State filters
      (dom/div {:className "flex flex-wrap items-center gap-2"}
        (dom/span {:className "text-xs font-medium text-gray-500 dark:text-gray-400 mr-1"} "State:")
        (for [{:keys [key label]} state-options]
          (filter-pill label (= current-state key)
            (fn [] (comp/transact! this [(mutations/set-filter {:filter-key :state :value key})])))))

      ;; Review filters
      (dom/div {:className "flex flex-wrap items-center gap-2"}
        (dom/span {:className "text-xs font-medium text-gray-500 dark:text-gray-400 mr-1"} "Review:")
        (for [{:keys [key label]} review-options]
          (filter-pill label (= current-review key)
            (fn [] (comp/transact! this [(mutations/set-filter {:filter-key :review :value key})])))))

      ;; Sort
      (dom/div {:className "flex items-center gap-2"}
        (dom/span {:className "text-xs font-medium text-gray-500 dark:text-gray-400 mr-1"} "Sort:")
        (dom/select {:value     (or (name sort-by) "updated")
                     :onChange  (fn [e]
                                 (comp/transact! this [(mutations/set-sort {:sort-key (keyword (.. e -target -value))})]))
                     :className "text-xs bg-gray-100 dark:bg-gray-800 border-0 rounded-lg px-3 py-1.5 text-gray-700 dark:text-gray-300 focus:ring-2 focus:ring-blue-500/50"}
          (for [{:keys [key label]} sort-options]
            (dom/option {:key key :value (name key)} label)))))))

(def ui-filter-bar (comp/factory FilterBar))

(ns app.ui.search
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [com.fulcrologic.fulcro.mutations :as m]
    [app.mutations :as mutations]))

(defsc SearchBar [this {:search/keys [input]}]
  {:query         [:search/id :search/input]
   :ident         (fn [] [:component/id :search])
   :initial-state {:search/id :main :search/input ""}}

  (let [on-submit (fn [e]
                    (.preventDefault e)
                    (when (seq input)
                      (comp/transact! this [(mutations/load-prs {:username input})])))]
    (dom/form {:onSubmit  on-submit
               :className "flex items-center gap-3 w-full max-w-lg"}
      (dom/div {:className "relative flex-1"}
        (dom/svg {:className "absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
                  :fill "none" :viewBox "0 0 24 24" :stroke "currentColor" :strokeWidth "2"}
          (dom/path {:strokeLinecap "round" :strokeLinejoin "round"
                     :d "M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"}))
        (dom/input {:type        "text"
                    :value       (or input "")
                    :placeholder "GitHub username..."
                    :className   "w-full pl-10 pr-4 py-2.5 bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-800 rounded-lg text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-blue-500/50 focus:border-blue-500 transition-colors"
                    :onChange    (fn [e]
                                  (m/set-string! this :search/input :event e))}))
      (dom/button {:type      "submit"
                   :className "px-4 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-lg transition-colors focus:outline-none focus:ring-2 focus:ring-blue-500/50"}
        "Search"))))

(def ui-search-bar (comp/factory SearchBar))

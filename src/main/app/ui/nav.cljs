(ns app.ui.nav
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [app.github.auth :as auth]
    [app.mutations :as mutations]))

(defsc NavBar [this {:nav/keys [dark-mode? logged-in?]}]
  {:query         [:nav/dark-mode? :nav/logged-in?]
   :ident         (fn [] [:component/id :nav])
   :initial-state {:nav/dark-mode? true :nav/logged-in? false}}

  (dom/nav {:className "border-b border-gray-200 dark:border-gray-800 bg-white dark:bg-gray-900"}
    (dom/div {:className "max-w-7xl mx-auto px-4 sm:px-6 lg:px-8"}
      (dom/div {:className "flex items-center justify-between h-14"}

        ;; Logo
        (dom/a {:href "/#/" :className "flex items-center gap-2"}
          (dom/svg {:className "w-6 h-6 text-blue-600" :fill "none" :viewBox "0 0 24 24" :stroke "currentColor" :strokeWidth "2"}
            (dom/path {:strokeLinecap "round" :strokeLinejoin "round"
                       :d "M4 6h16M4 12h16M4 18h7"}))
          (dom/span {:className "text-sm font-bold text-gray-900 dark:text-gray-100"} "PR Dashboard"))

        ;; Right side
        (dom/div {:className "flex items-center gap-3"}

          ;; Dark mode toggle
          (dom/button {:onClick   (fn []
                                    (comp/transact! this [(mutations/toggle-dark-mode {})])
                                    (.. js/document -documentElement -classList (toggle "dark")))
                       :className "p-2 text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-200 rounded-lg transition-colors"
                       :title     "Toggle dark mode"}
            (if dark-mode?
              (dom/svg {:className "w-4 h-4" :fill "none" :viewBox "0 0 24 24" :stroke "currentColor" :strokeWidth "2"}
                (dom/path {:strokeLinecap "round" :strokeLinejoin "round"
                           :d "M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z"}))
              (dom/svg {:className "w-4 h-4" :fill "none" :viewBox "0 0 24 24" :stroke "currentColor" :strokeWidth "2"}
                (dom/path {:strokeLinecap "round" :strokeLinejoin "round"
                           :d "M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z"}))))

          ;; Auth button
          (if logged-in?
            (dom/button {:onClick   (fn []
                                      (comp/transact! this [(auth/logout {})])
                                      (set! (.. js/window -location -href) "/#/"))
                         :className "px-3 py-1.5 text-xs font-medium text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-gray-100 border border-gray-200 dark:border-gray-700 rounded-lg transition-colors"}
              "Sign out")
            (dom/button {:onClick   auth/redirect-to-github!
                         :className "px-3 py-1.5 text-xs font-medium text-white bg-gray-800 hover:bg-gray-700 rounded-lg transition-colors"}
              "Sign in with GitHub")))))))

(def ui-nav-bar (comp/factory NavBar))

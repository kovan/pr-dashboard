(ns app.ui.landing
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [com.fulcrologic.fulcro.routing.dynamic-routing :as dr]
    [app.github.auth :as auth]))

(defsc LandingPage [this _]
  {:query         []
   :ident         (fn [] [:component/id :landing])
   :initial-state {}
   :route-segment [""]}

  (dom/div {:className "flex flex-col items-center justify-center min-h-[80vh] px-4"}
    ;; Hero
    (dom/div {:className "text-center max-w-2xl"}
      (dom/h1 {:className "text-4xl sm:text-5xl font-bold text-gray-900 dark:text-gray-100 mb-4"}
        "Track your PRs"
        (dom/br {})
        (dom/span {:className "text-blue-600"} "across every repo."))

      (dom/p {:className "text-lg text-gray-500 dark:text-gray-400 mb-8 max-w-lg mx-auto"}
        "A real-time dashboard for monitoring pull request status, reviews, CI, and staleness \u2014 all in one place.")

      ;; CTA
      (dom/div {:className "flex flex-col sm:flex-row items-center gap-4 justify-center"}
        (dom/button {:onClick   auth/redirect-to-github!
                     :className "inline-flex items-center gap-2 px-6 py-3 bg-gray-900 dark:bg-gray-100 text-white dark:text-gray-900 font-medium rounded-lg hover:bg-gray-800 dark:hover:bg-gray-200 transition-colors"}
          (dom/svg {:className "w-5 h-5" :fill "currentColor" :viewBox "0 0 24 24"}
            (dom/path {:d "M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"}))
          "Sign in with GitHub")

        (dom/span {:className "text-gray-400 text-sm"} "to get started")))

    ;; Features
    (dom/div {:className "grid grid-cols-1 sm:grid-cols-3 gap-6 mt-16 max-w-3xl"}
      (dom/div {:className "text-center p-4"}
        (dom/div {:className "text-2xl mb-2"} "\u26A1")
        (dom/h3 {:className "font-semibold text-gray-900 dark:text-gray-100 mb-1"} "Real-time status")
        (dom/p {:className "text-sm text-gray-500 dark:text-gray-400"} "CI checks, review decisions, merge conflicts \u2014 updated live."))

      (dom/div {:className "text-center p-4"}
        (dom/div {:className "text-2xl mb-2"} "\uD83D\uDD0D")
        (dom/h3 {:className "font-semibold text-gray-900 dark:text-gray-100 mb-1"} "Any GitHub user")
        (dom/p {:className "text-sm text-gray-500 dark:text-gray-400"} "Look up any username. See all their open PRs across every repo."))

      (dom/div {:className "text-center p-4"}
        (dom/div {:className "text-2xl mb-2"} "\uD83C\uDFAF")
        (dom/h3 {:className "font-semibold text-gray-900 dark:text-gray-100 mb-1"} "Smart filters")
        (dom/p {:className "text-sm text-gray-500 dark:text-gray-400"} "Filter by state, review status, CI. Sort by staleness, activity, repo.")))))

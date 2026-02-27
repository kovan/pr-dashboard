(ns app.ui.root
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [com.fulcrologic.fulcro.routing.dynamic-routing :as dr :refer [defrouter]]
    [app.ui.nav :as nav]
    [app.ui.landing :as landing]
    [app.ui.dashboard :as dashboard]
    [app.ui.auth-callback :as auth-callback]
    [app.github.auth :as auth]))

(defrouter MainRouter [this {:keys [current-state]}]
  {:router-targets [landing/LandingPage
                    dashboard/Dashboard
                    auth-callback/AuthCallback]}
  (case current-state
    :pending  (dom/div {:className "flex items-center justify-center min-h-[80vh]"}
               (dom/div {:className "w-8 h-8 border-2 border-gray-300 border-t-blue-600 rounded-full animate-spin"}))
    :failed   (dom/div {:className "text-center py-12 text-red-500"} "Something went wrong.")
    (dom/div {} "Loading...")))

(def ui-main-router (comp/factory MainRouter))

(defsc Root [this {:root/keys [router nav]}]
  {:query         [{:root/router (comp/get-query MainRouter)}
                   {:root/nav    (comp/get-query nav/NavBar)}]
   :initial-state {:root/router {}
                   :root/nav    {}}}

  (dom/div {:className "min-h-screen bg-gray-50 dark:bg-gray-950"}
    (nav/ui-nav-bar nav)
    (ui-main-router router)))

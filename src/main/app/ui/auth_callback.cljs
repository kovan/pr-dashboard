(ns app.ui.auth-callback
  (:require
    [com.fulcrologic.fulcro.components :as comp :refer [defsc]]
    [com.fulcrologic.fulcro.dom :as dom]
    [com.fulcrologic.fulcro.routing.dynamic-routing :as dr]
    [app.github.auth :as auth]))

(defsc AuthCallback [this _]
  {:query         []
   :ident         (fn [] [:component/id :auth-callback])
   :initial-state {}
   :route-segment ["auth-callback"]
   :componentDidMount (fn [this]
                        (auth/handle-auth-callback!))}

  (dom/div {:className "flex items-center justify-center min-h-[80vh]"}
    (dom/div {:className "text-center"}
      (dom/div {:className "w-8 h-8 border-2 border-gray-300 dark:border-gray-600 border-t-blue-600 rounded-full animate-spin mx-auto mb-4"})
      (dom/p {:className "text-gray-500 dark:text-gray-400"} "Completing sign in..."))))

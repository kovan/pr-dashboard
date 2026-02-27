(ns app.client
  (:require
    [app.application :refer [SPA]]
    [app.ui.root :as root]
    [app.routing :as routing]
    [com.fulcrologic.fulcro.application :as app]
    [clojure.string :as str]))

(defn- intercept-auth-callback!
  "If we landed on the auth-callback URL, extract the token, save it,
   and change hash to /dashboard before Fulcro routes."
  []
  (let [hash (.. js/window -location -hash)]
    (when (str/includes? hash "auth-callback")
      (let [qmark (.indexOf hash "?")]
        (when (pos? qmark)
          (let [params (js/URLSearchParams. (subs hash (inc qmark)))
                token  (.get params "token")]
            (when token
              (js/localStorage.setItem "gh-token" token)
              ;; Change hash before Fulcro reads it for routing
              (set! (.. js/window -location -hash) "/dashboard"))))))))

(defn ^:export init []
  (intercept-auth-callback!)
  (app/mount! SPA root/Root "app")
  (routing/start! SPA)
  (js/console.log "PR Dashboard initialized"))

(defn ^:export refresh []
  (app/mount! SPA root/Root "app")
  (js/console.log "Hot reload"))

(ns app.routing
  (:require
    [com.fulcrologic.fulcro.routing.dynamic-routing :as dr]
    [app.github.auth :as auth]
    [clojure.string :as str]))

(defn- hash->route
  "Convert hash URL to route segments. '/#/dashboard' → ['dashboard']
   Strips query parameters: '/#/auth-callback?token=x' → ['auth-callback']"
  [hash-str]
  (let [raw  (if (and hash-str (> (count hash-str) 1))
               (subs hash-str (if (str/starts-with? hash-str "#/") 2 1))
               "")
        ;; Strip query params
        path (first (str/split raw #"\?"))]
    (if (str/blank? path)
      [""]
      (vec (str/split path #"/")))))

(defn- install-hash-listener! [app]
  (.addEventListener js/window "hashchange"
    (fn [_]
      (let [hash  (.. js/window -location -hash)
            route (hash->route hash)]
        ;; Handle auth callback on hash change too
        (when (= (first route) "auth-callback")
          (auth/handle-auth-callback!))
        (dr/change-route! app route)))))

(defn start! [app]
  (dr/initialize! app)
  (auth/init-session!)
  (install-hash-listener! app)
  (let [hash  (.. js/window -location -hash)
        route (hash->route hash)]
    ;; Handle auth callback immediately if that's where we landed
    (when (= (first route) "auth-callback")
      (auth/handle-auth-callback!))
    (dr/change-route! app route)))

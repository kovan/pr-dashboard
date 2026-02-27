(ns app.routing
  (:require
    [com.fulcrologic.fulcro.routing.dynamic-routing :as dr]
    [app.github.auth :as auth]))

(defn- hash->route
  "Convert hash URL to route segments. '/#/dashboard' → ['dashboard']"
  [hash-str]
  (let [path (if (and hash-str (> (count hash-str) 1))
               (subs hash-str (if (= (subs hash-str 0 2) "#/") 2 1))
               "")]
    (if (empty? path)
      [""]
      (vec (.split path "/")))))

(defn- install-hash-listener! [app]
  (.addEventListener js/window "hashchange"
    (fn [_]
      (let [route (hash->route (.. js/window -location -hash))]
        (dr/change-route! app route)))))

(defn start! [app]
  (dr/initialize! app)
  (auth/init-session!)
  (install-hash-listener! app)
  (let [route (hash->route (.. js/window -location -hash))]
    (dr/change-route! app route)))

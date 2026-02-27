(ns app.client
  (:require
    [app.application :refer [SPA]]
    [app.ui.root :as root]
    [app.routing :as routing]
    [com.fulcrologic.fulcro.application :as app]))

(defn ^:export init []
  (app/mount! SPA root/Root "app")
  (routing/start! SPA)
  (js/console.log "PR Dashboard initialized"))

(defn ^:export refresh []
  (app/mount! SPA root/Root "app")
  (js/console.log "Hot reload"))

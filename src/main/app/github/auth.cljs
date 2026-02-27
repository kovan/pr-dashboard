(ns app.github.auth
  (:require
    [com.fulcrologic.fulcro.mutations :as m :refer [defmutation]]
    [com.fulcrologic.fulcro.components :as comp]
    [app.application :refer [SPA]]))

(def client-id
  (or (some-> js/window .-PR_DASHBOARD_CLIENT_ID)
      "Ov23ct8y7eBeW7heKtuo"))

(defn login-url []
  (let [redirect-uri (str (.. js/window -location -origin) "/api/auth/callback")
        state        (str (random-uuid))]
    (js/localStorage.setItem "oauth-state" state)
    (str "https://github.com/login/oauth/authorize"
         "?client_id=" client-id
         "&redirect_uri=" (js/encodeURIComponent redirect-uri)
         "&scope=read:user"
         "&state=" state)))

(defn redirect-to-github! []
  (set! (.. js/window -location -href) (login-url)))

(defn get-token []
  (js/localStorage.getItem "gh-token"))

(defn save-token! [token]
  (js/localStorage.setItem "gh-token" token))

(defn clear-token! []
  (js/localStorage.removeItem "gh-token"))

(defn logged-in? []
  (some? (get-token)))

(defmutation set-auth [{:keys [token]}]
  (action [{:keys [state]}]
    (when token
      (save-token! token))
    (swap! state (fn [s]
                   (-> s
                       (assoc-in [:component/id :nav :nav/logged-in?] (some? token)))))))

(defmutation logout [_]
  (action [{:keys [state]}]
    (clear-token!)
    (swap! state assoc-in [:component/id :nav :nav/logged-in?] false)))

(defn handle-auth-callback!
  "Called when the app loads at /auth-callback. Extracts token from URL params."
  []
  (let [hash-str  (.. js/window -location -hash)
        qmark-idx (.indexOf hash-str "?")
        hash-params (when (pos? qmark-idx)
                      (js/URLSearchParams. (subs hash-str (inc qmark-idx))))
        token     (when hash-params (.get hash-params "token"))]
    (when token
      (save-token! token)
      (comp/transact! SPA [(set-auth {:token token})])
      ;; Navigate to dashboard
      (set! (.. js/window -location -href) "/#/dashboard"))))

(defn init-session!
  "Restore session from localStorage on app start."
  []
  (let [token (get-token)]
    (comp/transact! SPA [(set-auth {:token token})])))

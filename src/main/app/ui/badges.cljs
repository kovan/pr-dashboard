(ns app.ui.badges
  (:require
    [com.fulcrologic.fulcro.dom :as dom]))

;; ---------------------------------------------------------------------------
;; State Badge (Open / Merged / Closed / Draft)
;; ---------------------------------------------------------------------------

(defn state-badge [{:pr/keys [state is-draft]}]
  (let [[label classes]
        (cond
          is-draft [:draft "bg-gray-600/20 text-gray-400 dark:bg-gray-500/20 dark:text-gray-400"]
          (= state :open)   [:open "bg-green-600/20 text-green-700 dark:bg-green-500/20 dark:text-green-400"]
          (= state :merged) [:merged "bg-purple-600/20 text-purple-700 dark:bg-purple-500/20 dark:text-purple-400"]
          (= state :closed) [:closed "bg-red-600/20 text-red-700 dark:bg-red-500/20 dark:text-red-400"]
          :else             [state "bg-gray-600/20 text-gray-600"])]
    (dom/span {:className (str "inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-xs font-medium " classes)}
      (dom/span {:className "w-2 h-2 rounded-full"
                 :style     (cond
                              is-draft     {:backgroundColor "#8b949e"}
                              (= state :open)   {:backgroundColor "#238636"}
                              (= state :merged) {:backgroundColor "#8957e5"}
                              (= state :closed) {:backgroundColor "#da3633"}
                              :else              {:backgroundColor "#8b949e"})})
      (name label))))

;; ---------------------------------------------------------------------------
;; CI Badge
;; ---------------------------------------------------------------------------

(defn ci-badge [ci-state]
  (when ci-state
    (let [[icon classes tooltip]
          (case ci-state
            :success  ["\u2713" "text-green-600 dark:text-green-400" "CI passing"]
            :failure  ["\u2717" "text-red-600 dark:text-red-400" "CI failing"]
            :pending  ["\u25CB" "text-yellow-600 dark:text-yellow-400 animate-pulse" "CI pending"]
            :error    ["!" "text-red-600 dark:text-red-400" "CI error"]
            ["\u2022" "text-gray-400" "CI unknown"])]
      (dom/span {:className (str "inline-flex items-center gap-1 text-xs font-medium " classes)
                 :title     tooltip}
        (dom/span {:className "text-sm"} icon)
        (dom/span {} (name ci-state))))))

;; ---------------------------------------------------------------------------
;; Review Badge
;; ---------------------------------------------------------------------------

(defn review-badge [review-decision]
  (when review-decision
    (let [[label classes]
          (case review-decision
            :approved         ["Approved" "bg-green-600/20 text-green-700 dark:bg-green-500/20 dark:text-green-400"]
            :changes_requested ["Changes" "bg-red-600/20 text-red-700 dark:bg-red-500/20 dark:text-red-400"]
            :review_required  ["Review needed" "bg-yellow-600/20 text-yellow-700 dark:bg-yellow-500/20 dark:text-yellow-400"]
            ["Unknown" "bg-gray-600/20 text-gray-600"])]
      (dom/span {:className (str "inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium " classes)}
        label))))

;; ---------------------------------------------------------------------------
;; Mergeable Badge
;; ---------------------------------------------------------------------------

(defn mergeable-badge [mergeable]
  (when (= mergeable :conflicting)
    (dom/span {:className "inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-red-600/20 text-red-700 dark:bg-red-500/20 dark:text-red-400"}
      "Conflicts")))

;; ---------------------------------------------------------------------------
;; Label Chip
;; ---------------------------------------------------------------------------

(defn label-chip [{:label/keys [name color]}]
  (let [bg-color (str "#" color)]
    (dom/span {:className "inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium"
               :style     {:backgroundColor (str bg-color "33")
                           :color           bg-color
                           :border          (str "1px solid " bg-color "66")}}
      name)))

;; ---------------------------------------------------------------------------
;; Staleness Indicator
;; ---------------------------------------------------------------------------

(defn staleness-indicator [days]
  (when (and days (pos? days))
    (let [[label classes]
          (cond
            (> days 30) [(str days "d") "text-red-500"]
            (> days 14) [(str days "d") "text-yellow-500"]
            (> days 7)  [(str days "d") "text-yellow-400"]
            :else       [(str days "d") "text-gray-400"])]
      (dom/span {:className (str "text-xs " classes)
                 :title     (str "Last updated " days " days ago")}
        label))))

;; ---------------------------------------------------------------------------
;; Diff Stats
;; ---------------------------------------------------------------------------

(defn diff-stats [{:pr/keys [additions deletions changed-files]}]
  (dom/span {:className "inline-flex items-center gap-2 text-xs text-gray-500 dark:text-gray-400"}
    (when (and additions (pos? additions))
      (dom/span {:className "text-green-600 dark:text-green-400"} (str "+" additions)))
    (when (and deletions (pos? deletions))
      (dom/span {:className "text-red-600 dark:text-red-400"} (str "-" deletions)))
    (when changed-files
      (dom/span {} (str changed-files " file" (when (not= changed-files 1) "s"))))))

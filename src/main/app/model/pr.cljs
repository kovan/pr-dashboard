(ns app.model.pr
  (:require
    [clojure.string :as str]))

(defn- parse-ci-state [commit-nodes]
  (let [commit (-> commit-nodes first :commit)
        rollup (:statusCheckRollup commit)]
    (when rollup
      (-> (:state rollup) str/lower-case keyword))))

(defn- parse-reviews [review-nodes]
  (->> review-nodes
       (mapv (fn [r]
               {:review/author (get-in r [:author :login])
                :review/state  (some-> (:state r) str/lower-case keyword)}))))

(defn- parse-labels [label-nodes]
  (mapv (fn [l]
          {:label/name  (:name l)
           :label/color (:color l)})
        label-nodes))

(defn- days-since [iso-date-str]
  (when iso-date-str
    (let [then (.getTime (js/Date. iso-date-str))
          now  (.getTime (js/Date.))]
      (js/Math.floor (/ (- now then) 86400000)))))

(defn parse-pr
  "Transform a GitHub GraphQL PullRequest node into our normalized shape."
  [node]
  (let [repo-name (get-in node [:repository :nameWithOwner])
        pr-number (:number node)
        pr-id     (str repo-name "#" pr-number)
        ci-state  (parse-ci-state (get-in node [:commits :nodes]))]
    {:pr/id              pr-id
     :pr/number          pr-number
     :pr/title           (:title node)
     :pr/url             (:url node)
     :pr/state           (-> (:state node) str/lower-case keyword)
     :pr/is-draft        (:isDraft node)
     :pr/created-at      (:createdAt node)
     :pr/updated-at      (:updatedAt node)
     :pr/days-stale      (days-since (:updatedAt node))
     :pr/mergeable       (some-> (:mergeable node) str/lower-case keyword)
     :pr/review-decision (some-> (:reviewDecision node) str/lower-case keyword)
     :pr/additions       (:additions node)
     :pr/deletions       (:deletions node)
     :pr/changed-files   (:changedFiles node)
     :pr/base-branch     (:baseRefName node)
     :pr/head-branch     (:headRefName node)
     :pr/ci-state        ci-state
     :pr/comment-count   (get-in node [:comments :totalCount])
     :pr/labels          (parse-labels (get-in node [:labels :nodes]))
     :pr/reviews         (parse-reviews (get-in node [:reviews :nodes]))
     :pr/review-requests (->> (get-in node [:reviewRequests :nodes])
                              (mapv (fn [rr]
                                      (or (get-in rr [:requestedReviewer :login])
                                          (get-in rr [:requestedReviewer :name])))))
     :pr/repo            repo-name
     :pr/repo-private    (get-in node [:repository :isPrivate])
     :pr/author          (get-in node [:author :login])
     :pr/author-avatar   (get-in node [:author :avatarUrl])}))

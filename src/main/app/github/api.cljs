(ns app.github.api
  (:require
    [app.github.auth :as auth]
    [app.model.pr :as pr-model]))

(def graphql-endpoint "https://api.github.com/graphql")

(def pr-query
  "query($searchQuery: String!, $cursor: String) {
     rateLimit {
       limit
       cost
       remaining
       resetAt
     }
     search(query: $searchQuery, type: ISSUE, first: 25, after: $cursor) {
       issueCount
       pageInfo {
         hasNextPage
         endCursor
       }
       edges {
         node {
           ... on PullRequest {
             number
             title
             url
             body
             state
             isDraft
             createdAt
             updatedAt
             mergeable
             reviewDecision
             additions
             deletions
             changedFiles
             baseRefName
             headRefName
             repository {
               nameWithOwner
               isPrivate
             }
             author {
               login
               avatarUrl
             }
             labels(first: 10) {
               nodes {
                 name
                 color
               }
             }
             comments {
               totalCount
             }
             reviews(first: 20) {
               nodes {
                 author { login avatarUrl }
                 state
               }
             }
             reviewRequests(first: 10) {
               nodes {
                 requestedReviewer {
                   ... on User { login }
                 }
               }
             }
             commits(last: 1) {
               nodes {
                 commit {
                   statusCheckRollup {
                     state
                     contexts(first: 50) {
                       nodes {
                         ... on CheckRun {
                           name
                           conclusion
                           status
                           detailsUrl
                         }
                         ... on StatusContext {
                           context
                           state
                           targetUrl
                         }
                       }
                     }
                   }
                 }
               }
             }
           }
         }
       }
     }
   }")

(defn fetch-graphql
  "Execute a GraphQL query against GitHub API. Returns a promise."
  [query variables]
  (let [token (auth/get-token)]
    (-> (js/fetch graphql-endpoint
          (clj->js {:method  "POST"
                    :headers {"Authorization" (str "Bearer " token)
                              "Content-Type"  "application/json"}
                    :body    (js/JSON.stringify
                               (clj->js {:query     query
                                         :variables variables}))}))
        (.then (fn [resp]
                 (if (.-ok resp)
                   (.json resp)
                   (throw (js/Error. (str "GitHub API error: " (.-status resp)))))))
        (.then (fn [json]
                 (js->clj json :keywordize-keys true))))))

(defn fetch-prs
  "Fetch pull requests for a given username. Returns a promise resolving to
   {:prs [...] :rate-limit {...} :page-info {...} :total-count n}"
  ([username] (fetch-prs username nil))
  ([username cursor]
   (-> (fetch-graphql pr-query {:searchQuery (str "is:pr is:open author:" username)
                                :cursor      cursor})
       (.then (fn [response]
                (let [search     (get-in response [:data :search])
                      rate-limit (get-in response [:data :rateLimit])
                      errors     (:errors response)]
                  (if errors
                    (throw (js/Error. (str "GraphQL errors: " (pr-str errors))))
                    {:prs         (mapv pr-model/parse-pr (map :node (:edges search)))
                     :rate-limit  rate-limit
                     :page-info   (:pageInfo search)
                     :total-count (:issueCount search)})))))))

(defn fetch-all-prs
  "Fetch all pages of PRs for a username. Returns a promise."
  ([username] (fetch-all-prs username nil []))
  ([username cursor acc]
   (-> (fetch-prs username cursor)
       (.then (fn [{:keys [prs page-info rate-limit total-count]}]
                (let [all-prs (into acc prs)]
                  (if (:hasNextPage page-info)
                    (fetch-all-prs username (:endCursor page-info) all-prs)
                    {:prs         all-prs
                     :rate-limit  rate-limit
                     :total-count total-count})))))))

(defn fetch-viewer
  "Fetch the authenticated user's login. Returns a promise resolving to the login string."
  []
  (-> (fetch-graphql "query { viewer { login } }" {})
      (.then (fn [response]
               (or (get-in response [:data :viewer :login])
                   (throw (js/Error. "Could not determine GitHub username")))))))

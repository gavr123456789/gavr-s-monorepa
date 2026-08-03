# Install

## Mac
`brew trust clojure/tools`  
`brew install clojure/tools/clojure`  
`brew upgrade clojure/tools/clojure`

## Linux
`yay -S clojure`  

# Create project
```
clojure -Ttools install io.github.seancorfield/deps-new '{:git/tag "v0.10.0"}' :as new
clojure -Tnew app :name my-project
cd my-project
clojure -X:run-x
```

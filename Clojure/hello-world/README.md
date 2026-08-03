# hello-world


## Usage
Run the project directly, via `:exec-fn`:

    $ clojure -X:run-x
    Hello, Clojure!

It runs this thingy  
```Clojure
:run-x {:ns-default hello-world.hello-world
          :exec-fn greet
          :exec-args {:name "Clojure"}
```
from `deps.edn`  

Run the project, overriding the name to be greeted:  

    $ clojure -X:run-x :name '"Someone"'
    Hello, Someone!

Run the project directly, via `:main-opts` (`-m hello-world.hello-world`):

    $ clojure -M:run-m
    Hello, World!

Run the project, overriding the name to be greeted:

    $ clojure -M:run-m Via-Main
    Hello, Via-Main!

Run the project's tests (they'll fail until you edit them):

    $ clojure -T:build test

Run the project's CI pipeline and build an uberjar (this will fail until you edit the tests to pass):

    $ clojure -T:build ci

This will produce an updated `pom.xml` file with synchronized dependencies inside the `META-INF`
directory inside `target/classes` and the uberjar in `target`. You can update the version (and SCM tag)
information in generated `pom.xml` by updating `build.clj`.

If you don't want the `pom.xml` file in your project, you can remove it. The `ci` task will
still generate a minimal `pom.xml` as part of the `uber` task, unless you remove `version`
from `build.clj`.

Run that uberjar:

    $ java -jar target/net.clojars.hello-world/hello-world-0.1.0-SNAPSHOT.jar

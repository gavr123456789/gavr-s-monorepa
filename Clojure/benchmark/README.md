type hinted clojure vs non-type-hinted

```bash
clojure -J-Xms2g -J-Xmx2g -M -m type-hints-bench 20000 12
```

```bash
nodes: 20000 random edges/node: 12
hinted result:   3.9688958164907353
unhinted result: 3.9688958164907353
```

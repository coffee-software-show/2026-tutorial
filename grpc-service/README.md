# list services, and describe ours
grpcurl -plaintext localhost:9090 list
grpcurl -plaintext localhost:9090 describe animals.AnimalsService

# all animals
grpcurl -plaintext localhost:9090 animals.AnimalsService/All

# search (Elasticsearch, fuzzy - "layzy" finds Garfield)
grpcurl -plaintext -d '{"query":"dog"}' localhost:9090 animals.AnimalsService/Search
grpcurl -plaintext -d '{"query":"layzy"}' localhost:9090 animals.AnimalsService/Search

# find by id
grpcurl -plaintext -d '{"id":1}' localhost:9090 animals.AnimalsService/FindById

# unknown id -> Code: NotFound, Message: no animal found with id 999
grpcurl -plaintext -d '{"id":999}' localhost:9090 animals.AnimalsService/FindById
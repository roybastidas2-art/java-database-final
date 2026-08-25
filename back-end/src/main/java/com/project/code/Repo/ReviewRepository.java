package com.project.code.Repo;


@repository
public interface ReviewRepository extends MongoRepository<Review,String> {

List<Review> findByStoreIdAndProductId(Long storeId, Long productId);

}

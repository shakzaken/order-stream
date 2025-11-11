package com.yakir.orderstream.orders.audit;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditRecordsRepository extends MongoRepository<AuditRecord,String> {
}

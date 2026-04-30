package com.ecommerce.modules.order.repository;

import com.ecommerce.modules.order.entity.Address;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, UUID> {}

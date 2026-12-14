package com.ignishers.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.ignishers.pojo.Wallet;

public interface WalletRepository extends CrudRepository<Wallet, Long> {

	Optional<Wallet> findByCustomerId(Long customerId);
}

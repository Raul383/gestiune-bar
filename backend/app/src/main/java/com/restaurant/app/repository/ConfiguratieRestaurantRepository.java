
package com.restaurant.app.repository;

import com.restaurant.app.entity.ConfiguratieRestaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfiguratieRestaurantRepository
        extends JpaRepository<ConfiguratieRestaurant, Long> {
}

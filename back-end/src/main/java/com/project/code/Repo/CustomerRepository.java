package com.project.code.Repo;

import com.project.code.Model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Buscar un cliente por su dirección de correo electrónico
    Customer findByEmail(String email);

    // Buscar un cliente por su ID
    Customer findCustomerById(Long id);

    // Buscar clientes por su nombre exacto
    List<Customer> findByName(String name);

    // Buscar un cliente por su número de teléfono
    Customer findByPhone(String phone);

    // Buscar clientes cuyo nombre contenga una palabra clave (ignorando mayúsculas/minúsculas)
    List<Customer> findByNameContainingIgnoreCase(String keyword);
}



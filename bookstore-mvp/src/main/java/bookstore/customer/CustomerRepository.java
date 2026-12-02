package bookstore.customer;

import bookstore.customer.Customer.CustomerIdentifier;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

public interface CustomerRepository extends CrudRepository<Customer, CustomerIdentifier> {

    @Override
    Streamable<Customer> findAll();
}

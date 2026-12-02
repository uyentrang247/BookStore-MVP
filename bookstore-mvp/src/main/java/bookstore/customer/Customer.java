package bookstore.customer;

import bookstore.customer.Customer.CustomerIdentifier;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Theo tai lieu Salespoint (UserAccount Limitation):
 * UserAccount khong the ke thua truc tiep ma duoc boc (wrap) qua quan he @OneToOne
 * de bo sung thong tin rieng cua khach hang (dia chi, so dien thoai).
 */
@Entity
public class Customer extends AbstractAggregateRoot<CustomerIdentifier> {

    private @EmbeddedId CustomerIdentifier id = new CustomerIdentifier();

    private String address;
    private String phone;

    @OneToOne
    private UserAccount userAccount;

    @SuppressWarnings("unused")
    private Customer() {}

    public Customer(UserAccount userAccount, String address, String phone) {
        this.userAccount = userAccount;
        this.address = address;
        this.phone = phone;
    }

    @Override
    public CustomerIdentifier getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    @Embeddable
    public static final class CustomerIdentifier implements Identifier, Serializable {

        private static final long serialVersionUID = 1L;
        private final UUID identifier;

        CustomerIdentifier() {
            this(UUID.randomUUID());
        }

        CustomerIdentifier(UUID identifier) {
            this.identifier = identifier;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(identifier);
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            }
            if (!(obj instanceof CustomerIdentifier that)) {
                return false;
            }
            return Objects.equals(this.identifier, that.identifier);
        }
    }
}

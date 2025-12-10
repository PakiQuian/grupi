package ar.edu.itba.paw.models.db;

import javax.persistence.*;
import java.util.Set;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "company_id_seq")
    @SequenceGenerator(name = "company_id_seq", sequenceName = "company_id_seq", allocationSize = 1)
    private int id;

    @Column(nullable = false, unique = true, length = 30)
    private String name;

    @Column(nullable = false, length = 100)
    private String address;

    @Column(nullable = false, length = 30)
    private String email;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(nullable = false)
    private boolean validated;

    @Column(nullable = false)
    private String cbu;

    @Column(name = "document_id")
    private Integer documentId;

    @OneToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "company")
    private Set<Product> products;

    /* default */
    protected Company() {
    }

    public Company(
            final String name,
            final String address,
            final String email,
            final String phone,
            final boolean validated,
            final String cbu,
            final Integer documentId,
            final User owner
    ) {
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.validated = validated;
        this.cbu = cbu;
        this.documentId = documentId;
        this.owner = owner;
    }

    public Company(
            final int id,
            final String name,
            final String address,
            final String email,
            final String phone,
            final boolean validated,
            final String cbu,
            final Integer documentId,
            final User owner
    ) {
        this(name, address, email, phone, validated, cbu, documentId, owner);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isValidated() {
        return validated;
    }

    public void setValidated(boolean validated) {
        this.validated = validated;
    }

    public String getCbu() {
        return cbu;
    }

    public void setCbu(String cbu) {
        this.cbu = cbu;
    }

    public Integer getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Integer documentId) {
        this.documentId = documentId;
    }

    public User getOwner() {
        return owner;
    }

    public Set<Product> getProducts() {
        return products;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof Company c && id == c.id);
    }

}
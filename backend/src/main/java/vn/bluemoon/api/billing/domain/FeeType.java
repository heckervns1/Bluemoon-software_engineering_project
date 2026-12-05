package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "fee_types")
public class FeeType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_basis", nullable = false, length = 30)
    private CalculationBasis calculationBasis;

    @Column(nullable = false)
    private boolean mandatory;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public CalculationBasis getCalculationBasis() { return calculationBasis; }
    public boolean isMandatory() { return mandatory; }
}
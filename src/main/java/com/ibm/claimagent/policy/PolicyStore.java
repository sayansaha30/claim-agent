package com.ibm.claimagent.policy;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PolicyStore {

    private final Map<String, Policy> policies = new HashMap<>();

    public PolicyStore() {
        seed();
    }

    private void seed() {
        // ── Original 3 policies ─────────────────────────────────────────────
        policies.put("POL-001", Policy.builder()
                .policyId("POL-001")
                .customerId("CUST-001")
                .holderName("Jane Doe")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "HAIL", "FLOOD", "FIRE", "THEFT"))
                .deductible(500.0)
                .limits(50000.0)
                .effectiveDate("2023-07-01")
                .expiryDate("2026-06-30")
                .vehicle(Vehicle.builder().make("Toyota").model("Camry").year(2022)
                        .vin("4T1BF1FK5CU123456").type("SEDAN").build())
                .build());

        policies.put("POL-002", Policy.builder()
                .policyId("POL-002")
                .customerId("CUST-002")
                .holderName("John Smith")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "THEFT"))
                .deductible(1000.0)
                .limits(25000.0)
                .effectiveDate("2023-11-15")
                .expiryDate("2025-11-15")
                .vehicle(Vehicle.builder().make("Ford").model("F-150").year(2020)
                        .vin("1FTEW1EP0LFA12345").type("TRUCK").build())
                .build());

        policies.put("POL-003", Policy.builder()
                .policyId("POL-003")
                .customerId("CUST-003")
                .holderName("Alice Johnson")
                .status("EXPIRED")
                .coverageType(List.of("COLLISION", "HAIL"))
                .deductible(750.0)
                .limits(30000.0)
                .effectiveDate("2023-01-01")
                .expiryDate("2024-01-01")
                .vehicle(Vehicle.builder().make("Honda").model("CR-V").year(2019)
                        .vin("2HKRM4H79KH123456").type("SUV").build())
                .build());

        // ── Extended seed: CUST-004 through CUST-014 ────────────────────────
        policies.put("POL-004", Policy.builder()
                .policyId("POL-004")
                .customerId("CUST-004")
                .holderName("Michael Brown")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "HAIL", "THEFT"))
                .deductible(500.0)
                .limits(40000.0)
                .effectiveDate("2024-01-15")
                .expiryDate("2026-01-15")
                .vehicle(Vehicle.builder().make("Chevrolet").model("Equinox").year(2021)
                        .vin("3GNAXUEV0ML123456").type("SUV").build())
                .build());

        policies.put("POL-005", Policy.builder()
                .policyId("POL-005")
                .customerId("CUST-005")
                .holderName("Sarah Williams")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION"))
                .deductible(1500.0)
                .limits(15000.0)
                .effectiveDate("2024-03-01")
                .expiryDate("2026-03-01")
                .vehicle(Vehicle.builder().make("Hyundai").model("Tucson").year(2020)
                        .vin("KM8J3CA47LU123456").type("SUV").build())
                .build());

        policies.put("POL-006", Policy.builder()
                .policyId("POL-006")
                .customerId("CUST-006")
                .holderName("David Garcia")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "HAIL", "FLOOD", "FIRE", "THEFT"))
                .deductible(250.0)
                .limits(60000.0)
                .effectiveDate("2024-06-01")
                .expiryDate("2027-06-01")
                .vehicle(Vehicle.builder().make("BMW").model("X5").year(2023)
                        .vin("5UXCR6C08P9N12345").type("SUV").build())
                .build());

        policies.put("POL-007", Policy.builder()
                .policyId("POL-007")
                .customerId("CUST-007")
                .holderName("Lisa Martinez")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "THEFT", "FIRE"))
                .deductible(750.0)
                .limits(35000.0)
                .effectiveDate("2023-09-01")
                .expiryDate("2025-09-01")
                .vehicle(Vehicle.builder().make("Nissan").model("Rogue").year(2021)
                        .vin("5N1AT2MV6MC123456").type("SUV").build())
                .build());

        policies.put("POL-008", Policy.builder()
                .policyId("POL-008")
                .customerId("CUST-008")
                .holderName("James Wilson")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "HAIL"))
                .deductible(500.0)
                .limits(20000.0)
                .effectiveDate("2024-02-01")
                .expiryDate("2026-02-01")
                .vehicle(Vehicle.builder().make("Jeep").model("Wrangler").year(2022)
                        .vin("1C4HJXEG0NW123456").type("SUV").build())
                .build());

        policies.put("POL-009", Policy.builder()
                .policyId("POL-009")
                .customerId("CUST-009")
                .holderName("Patricia Anderson")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "HAIL", "FLOOD"))
                .deductible(1000.0)
                .limits(45000.0)
                .effectiveDate("2023-12-01")
                .expiryDate("2025-12-01")
                .vehicle(Vehicle.builder().make("Tesla").model("Model 3").year(2023)
                        .vin("5YJ3E1EA6PF123456").type("SEDAN").build())
                .build());

        policies.put("POL-010", Policy.builder()
                .policyId("POL-010")
                .customerId("CUST-010")
                .holderName("Robert Taylor")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "THEFT"))
                .deductible(500.0)
                .limits(22000.0)
                .effectiveDate("2024-04-01")
                .expiryDate("2026-04-01")
                .vehicle(Vehicle.builder().make("Honda").model("Civic").year(2021)
                        .vin("19XFC2F62ME123456").type("SEDAN").build())
                .build());

        policies.put("POL-011", Policy.builder()
                .policyId("POL-011")
                .customerId("CUST-011")
                .holderName("Jennifer Thomas")
                .status("CANCELLED")
                .coverageType(List.of("COLLISION", "HAIL", "FIRE"))
                .deductible(750.0)
                .limits(28000.0)
                .effectiveDate("2022-08-01")
                .expiryDate("2024-08-01")
                .vehicle(Vehicle.builder().make("Subaru").model("Outback").year(2020)
                        .vin("4S4BSANC9L3123456").type("SUV").build())
                .build());

        policies.put("POL-012", Policy.builder()
                .policyId("POL-012")
                .customerId("CUST-012")
                .holderName("Charles Jackson")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "HAIL", "FLOOD", "FIRE", "THEFT"))
                .deductible(1000.0)
                .limits(55000.0)
                .effectiveDate("2024-05-15")
                .expiryDate("2027-05-15")
                .vehicle(Vehicle.builder().make("Ram").model("1500").year(2022)
                        .vin("1C6SRFFT0NN123456").type("TRUCK").build())
                .build());

        policies.put("POL-013", Policy.builder()
                .policyId("POL-013")
                .customerId("CUST-013")
                .holderName("Barbara White")
                .status("EXPIRED")
                .coverageType(List.of("COLLISION"))
                .deductible(1500.0)
                .limits(12000.0)
                .effectiveDate("2022-03-01")
                .expiryDate("2024-03-01")
                .vehicle(Vehicle.builder().make("Yamaha").model("MT-07").year(2019)
                        .vin("JYARM35E8KA123456").type("MOTORCYCLE").build())
                .build());

        policies.put("POL-014", Policy.builder()
                .policyId("POL-014")
                .customerId("CUST-014")
                .holderName("Daniel Harris")
                .status("ACTIVE")
                .coverageType(List.of("COLLISION", "HAIL", "THEFT", "FIRE"))
                .deductible(500.0)
                .limits(38000.0)
                .effectiveDate("2024-07-01")
                .expiryDate("2026-07-01")
                .vehicle(Vehicle.builder().make("Mazda").model("CX-5").year(2023)
                        .vin("JM3KFBCM4P0123456").type("SUV").build())
                .build());
    }

    public Policy findById(String policyId) {
        return policies.get(policyId);
    }
}

package com.example.domain

data class PhysicalConstant(
    val symbol: String,
    val name: String,
    val numericValue: Double,
    val unit: String,
    val category: String
)

object PhysicalConstants {
    val all: List<PhysicalConstant> = listOf(
        PhysicalConstant("φ", "Golden Ratio", 1.618033988749895, "dimensionless", "Mathematics"),
        PhysicalConstant("c₀", "Speed of Light", 299792458.0, "m/s", "Physics"),
        PhysicalConstant("g₀", "Standard Gravity", 9.80665, "m/s²", "Physics"),
        PhysicalConstant("G₀", "Gravitational Constant", 6.67430e-11, "m³/(kg·s²)", "Physics"),
        PhysicalConstant("hₚ", "Planck Constant", 6.62607015e-34, "J·s", "Quantum"),
        PhysicalConstant("e₀", "Elementary Charge", 1.602176634e-19, "C", "Physics"),
        PhysicalConstant("Nₐ", "Avogadro Constant", 6.02214076e23, "mol⁻¹", "Chemistry"),
        PhysicalConstant("R₀", "Ideal Gas Constant", 8.314462618, "J/(mol·K)", "Chemistry"),
        PhysicalConstant("kᵦ", "Boltzmann Constant", 1.380649e-23, "J/K", "Thermodynamics")
    )

    val bySymbol: Map<String, Double> = all.associate { it.symbol to it.numericValue }
}

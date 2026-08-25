package com.example.dossierr.domain.template.engineering

import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.template.engineering.professions.ChemicalEngineerTemplate
import com.example.dossierr.domain.template.engineering.professions.CivilEngineerTemplate
import com.example.dossierr.domain.template.engineering.professions.ComputerScienceEngineerTemplate
import com.example.dossierr.domain.template.engineering.professions.ElectricalEngineerTemplate
import com.example.dossierr.domain.template.engineering.professions.ElectronicsEngineerTemplate
import com.example.dossierr.domain.template.engineering.professions.MechanicalEngineerTemplate

object EngineeringTemplate {

    fun getPreference(
        profession: Profession
    ): CategoryPreference {

        return when (profession) {

            Profession.COMPUTER_SCIENCE_ENGINEER ->
                ComputerScienceEngineerTemplate.getPreference()

            Profession.CIVIL_ENGINEER ->
                CivilEngineerTemplate.getPreference()

            Profession.MECHANICAL_ENGINEER ->
                MechanicalEngineerTemplate.getPreference()

            Profession.ELECTRICAL_ENGINEER ->
                ElectricalEngineerTemplate.getPreference()

            Profession.ELECTRONICS_ENGINEER ->
                ElectronicsEngineerTemplate.getPreference()

            Profession.CHEMICAL_ENGINEER ->
                ChemicalEngineerTemplate.getPreference()

            else ->
                throw IllegalArgumentException(
                    "Unsupported engineering profession: $profession"
                )
        }
    }
}
package com.pet.system.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pet.system.model.Animal;
import com.pet.system.model.Disease;
import com.pet.system.model.Vaccination;
import com.pet.system.repository.DiseaseRepository;
import com.pet.system.repository.VaccinationRepository;
import org.springframework.stereotype.Service;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final DiseaseRepository diseaseRepository;
    private final VaccinationRepository vaccinationRepository;

    public ReportService(DiseaseRepository diseaseRepository, VaccinationRepository vaccinationRepository) {
        this.diseaseRepository = diseaseRepository;
        this.vaccinationRepository = vaccinationRepository;
    }

    public byte[] generatePdfReport(String locationName, Map<String, Object> weatherData, Animal animal, 
                                     ClimateSuitabilityEngine.SuitabilityResult suitability) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Font configurations
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Color.DARK_GRAY);
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.GRAY);
            Font sectionHeadingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(41, 128, 185));
            Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);
            Font boldTextFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.BLACK);

            // Title
            Paragraph title = new Paragraph("Climate Suitability & Smart Care Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(5);
            document.add(title);

            Paragraph subtitle = new Paragraph("Climate-Based Animal Suitability & Smart Pet Recommendation System", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            // 1. Report Metadata / Location Details
            document.add(new Paragraph("ENVIRONMENTAL CLIMATE PROFILE", sectionHeadingFont));
            document.add(new Paragraph("---------------------------------------------------------------------------------------------------------------------------------"));
            
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(15);
            
            table.addCell(createCell("Location Analyzed:", boldTextFont));
            table.addCell(createCell(locationName, textFont));
            
            table.addCell(createCell("Current Temperature:", boldTextFont));
            table.addCell(createCell(weatherData.get("temperature").toString() + " °C", textFont));
            
            table.addCell(createCell("Relative Humidity:", boldTextFont));
            table.addCell(createCell(weatherData.get("humidity").toString() + " %", textFont));
            
            table.addCell(createCell("Typical Season / Climate:", boldTextFont));
            table.addCell(createCell(weatherData.get("season").toString() + " (" + weatherData.get("climateType").toString() + ")", textFont));
            
            table.addCell(createCell("Wind Speed:", boldTextFont));
            table.addCell(createCell(weatherData.get("windSpeed").toString() + " m/s", textFont));

            table.addCell(createCell("Altitude:", boldTextFont));
            table.addCell(createCell(weatherData.get("altitude").toString() + " meters", textFont));
            
            document.add(table);

            // 2. Animal Metadata
            document.add(new Paragraph("ANIMAL PROFILE", sectionHeadingFont));
            document.add(new Paragraph("---------------------------------------------------------------------------------------------------------------------------------"));
            
            PdfPTable animalTable = new PdfPTable(2);
            animalTable.setWidthPercentage(100);
            animalTable.setSpacingBefore(10);
            animalTable.setSpacingAfter(15);
            
            animalTable.addCell(createCell("Animal Name:", boldTextFont));
            animalTable.addCell(createCell(animal.getName() + " (" + animal.getScientificName() + ")", textFont));
            
            animalTable.addCell(createCell("Breed / Category:", boldTextFont));
            animalTable.addCell(createCell(animal.getBreed() + " / " + animal.getCategory(), textFont));
            
            animalTable.addCell(createCell("Expected Lifespan:", boldTextFont));
            animalTable.addCell(createCell(animal.getLifespan(), textFont));
            
            animalTable.addCell(createCell("Native Region & Habitat:", boldTextFont));
            animalTable.addCell(createCell(animal.getNativeRegion() + " (" + animal.getHabitat() + ")", textFont));
            
            animalTable.addCell(createCell("Preferred Temp Range:", boldTextFont));
            animalTable.addCell(createCell(animal.getTempMin() + "°C to " + animal.getTempMax() + "°C", textFont));
            
            animalTable.addCell(createCell("Preferred Humidity Range:", boldTextFont));
            animalTable.addCell(createCell(animal.getHumidityMin() + "% to " + animal.getHumidityMax() + "%", textFont));
            
            document.add(animalTable);

            // 3. Climate Suitability Score
            document.add(new Paragraph("CLIMATE COMPATIBILITY ANALYSIS", sectionHeadingFont));
            document.add(new Paragraph("---------------------------------------------------------------------------------------------------------------------------------"));
            
            // Choose color based on score category
            Color categoryColor = Color.RED;
            if (suitability.getScore() >= 90) categoryColor = new Color(39, 174, 96); // Green
            else if (suitability.getScore() >= 70) categoryColor = new Color(241, 196, 15); // Yellow/Orange
            else if (suitability.getScore() >= 50) categoryColor = new Color(230, 126, 34); // Orange
            
            Font scoreFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, categoryColor);
            Paragraph scorePara = new Paragraph("SUITABILITY SCORE: " + suitability.getScore() + "% (" + suitability.getCategory() + ")", scoreFont);
            scorePara.setSpacingBefore(10);
            scorePara.setSpacingAfter(10);
            document.add(scorePara);

            Paragraph explanation = new Paragraph("Assessment: " + suitability.getExplanation(), textFont);
            explanation.setSpacingAfter(15);
            document.add(explanation);

            Paragraph reasonHeader = new Paragraph("Matching Breakdown & Scientific Reasons:", boldTextFont);
            reasonHeader.setSpacingAfter(5);
            document.add(reasonHeader);

            for (String reason : suitability.getReasons()) {
                Paragraph r = new Paragraph("• " + reason, textFont);
                r.setIndentationLeft(20);
                r.setSpacingAfter(3);
                document.add(r);
            }
            document.add(new Paragraph(" "));

            // 4. Care Guidelines
            document.add(new Paragraph("SMART ANIMAL CARE GUIDELINES", sectionHeadingFont));
            document.add(new Paragraph("---------------------------------------------------------------------------------------------------------------------------------"));
            
            Paragraph foodPara = new Paragraph("Food & Nutrition: ", boldTextFont);
            foodPara.add(new Phrase(animal.getFood(), textFont));
            foodPara.setSpacingBefore(10);
            foodPara.setSpacingAfter(5);
            document.add(foodPara);

            Paragraph waterPara = new Paragraph("Water Requirements: ", boldTextFont);
            waterPara.add(new Phrase(animal.getWaterRequirement(), textFont));
            waterPara.setSpacingAfter(5);
            document.add(waterPara);

            Paragraph exercisePara = new Paragraph("Exercise & Grooming: ", boldTextFont);
            exercisePara.add(new Phrase("Requires " + animal.getExerciseLevel() + " exercise level and " + animal.getGroomingLevel() + " grooming level.", textFont));
            exercisePara.setSpacingAfter(5);
            document.add(exercisePara);

            Paragraph shelterPara = new Paragraph("Shelter Requirements: ", boldTextFont);
            shelterPara.add(new Phrase(animal.getShelterRequirement(), textFont));
            shelterPara.setSpacingAfter(15);
            document.add(shelterPara);

            // Fetch diseases and vaccines for completeness
            List<Disease> diseases = diseaseRepository.findByAnimalId(animal.getId());
            if (!diseases.isEmpty()) {
                Paragraph diseaseHead = new Paragraph("Common Diseases & Preventative Health:", boldTextFont);
                diseaseHead.setSpacingAfter(5);
                document.add(diseaseHead);
                for (Disease d : diseases) {
                    Paragraph dp = new Paragraph("• " + d.getName() + " - Symptoms: " + d.getSymptoms() + " | Prevention: " + d.getPrevention(), textFont);
                    dp.setIndentationLeft(20);
                    dp.setSpacingAfter(3);
                    document.add(dp);
                }
                document.add(new Paragraph(" "));
            }

            List<Vaccination> vaccines = vaccinationRepository.findByAnimalId(animal.getId());
            if (!vaccines.isEmpty()) {
                Paragraph vaccineHead = new Paragraph("Recommended Vaccination Schedule:", boldTextFont);
                vaccineHead.setSpacingAfter(5);
                document.add(vaccineHead);
                for (Vaccination v : vaccines) {
                    Paragraph vp = new Paragraph("• " + v.getName() + " (at " + v.getScheduleWeeks() + " weeks) - Importance: " + v.getImportance() + " | " + v.getDescription(), textFont);
                    vp.setIndentationLeft(20);
                    vp.setSpacingAfter(3);
                    document.add(vp);
                }
            }

            document.close();
        } catch (DocumentException e) {
            System.out.println("Error generating PDF: " + e.getMessage());
        }

        return out.toByteArray();
    }

    private PdfPCell createCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setPadding(5);
        return cell;
    }
}

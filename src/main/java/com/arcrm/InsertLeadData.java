package com.arcrm;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.PropertyMapper.Source;
import org.springframework.stereotype.Component;

import com.arcrm.model.Lead;
import com.arcrm.model.SourceInfo;
import com.arcrm.model.WonInfo;
import com.arcrm.repository.LeadRepository;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
@Slf4j
public class InsertLeadData implements CommandLineRunner {

    @Autowired
    private LeadRepository leadRepository;

    @Override
    public void run(String... args) throws Exception {
        for(int i=0;i<1000;i++){
        String filePath = "/app/config/Leads/Leads_Short.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                log.info("Data line : {}",line);
                if (data.length >= 6) {
                    Lead lead = new Lead();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yy");
                    lead.setLeadDate(LocalDate.parse(data[1], formatter));
                    lead.setLeadOwner(data[0]);
                    lead.setContactName(data[2]);
                    lead.setMobileNumber(data[3]);
                    lead.setLeadStage(data[4]);
                    lead.setExpectedRevenue(new BigDecimal(4000));
                    Map<String, String> leadInfoExtnAttr = Map.of(
                            "nextFollow-upOn", "2025-05-08T11:17",
                            "description", "description",
                            "nextFollow-upNotes", "Next Follow-up Notes"
                    );
                    lead.setLeadInfoExtnAttr(leadInfoExtnAttr);
                    // lead.setNextFollowUpOn(null);
                    // lead.setNextFollowUpNotes(data[7]);
                    lead.setEmailAddress(data[8]);
                    lead.setLeadOwnerEmail("t@t.t");
                    SourceInfo sourceInfo = new SourceInfo();
                    sourceInfo.setLeadSource(data[16]);
                    sourceInfo.setCampaignName(data[17]);
                    sourceInfo.setCampaignTeam(data[21]);
                    sourceInfo.setCampaignContent(data[22]);
                    sourceInfo.setCreatedBy(data[14]);
                    lead.setSourceInfo(sourceInfo);
                    leadRepository.save(lead);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    }
}

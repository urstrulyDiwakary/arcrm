package com.arcrm.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.OutBoundMails;
import com.arcrm.repository.OutBoundMailsRepository;

@Service
public class OutBoundMailService {
	
	@Autowired
	private OutBoundMailsRepository outBoundMailsRepository;
	
	public List<OutBoundMails> getAllOutBoundMails(){
		return outBoundMailsRepository.findAll();
	}

	public OutBoundMails createOutBoundMail(OutBoundMails outBoundMails) {
		return outBoundMailsRepository.save(outBoundMails);
	}

	public OutBoundMails getOutBoundMailById(Long id) {
		return outBoundMailsRepository.findById(id).orElse(null);
	}

    public void deleteScheduledNotifications(String name, Long id) {
		outBoundMailsRepository.deleteByReasonAndModuleId(name, id.toString());
    }
}

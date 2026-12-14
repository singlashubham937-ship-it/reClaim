package com.reclaim.service;

import com.reclaim.enums.ClaimStatus;
import com.reclaim.enums.ItemStatus;
import com.reclaim.model.Claim;
import com.reclaim.model.Handover;
import com.reclaim.repository.HandoverRepository;
import com.reclaim.util.IdGenerator;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class HandoverService {
    private HandoverRepository handoverRepository;
    private ClaimService claimService;
    private NotificationService notificationService;

    public HandoverService(HandoverRepository handoverRepository, ClaimService claimService, NotificationService notificationService) {
        this.handoverRepository = handoverRepository;
        this.claimService = claimService;
        this.notificationService = notificationService;
    }

    public Handover startHandover(int claimId, String location, String remarks) {
        Claim claim = claimService.getClaimById(claimId);
        if (claim == null) throw new IllegalArgumentException("Claim #" + claimId + " not found.");
        if (claim.getClaimStatus() != ClaimStatus.APPROVED)
            throw new IllegalStateException("Claim #" + claimId + " must be APPROVED before handover. Current: " + claim.getClaimStatus());
        if (handoverRepository.getHandoverByClaimId(claimId) != null)
            throw new IllegalStateException("A handover already exists for claim #" + claimId);

        int handoverId = IdGenerator.nextHandoverId();
        Handover handover = new Handover(handoverId, claim.getItemId(), claimId,
                claim.getFinderId(), claim.getStudentId(), LocalDateTime.now(), location, remarks, false);
        handoverRepository.addHandover(handover);

        if (notificationService != null) {
            notificationService.sendNotification(claim.getStudentId(),
                    "Handover scheduled for your item at: " + location + ". Handover ID: " + handoverId);
        }
        System.out.println("Handover #" + handoverId + " created for claim #" + claimId + " at " + location);
        return handover;
    }

    public void confirmHandover(int handoverId, int confirmingUserId) {
        Handover handover = handoverRepository.getHandoverById(handoverId);
        if (handover == null) throw new IllegalArgumentException("Handover #" + handoverId + " not found.");
        if (handover.isConfirmed()) throw new IllegalStateException("Handover #" + handoverId + " already confirmed.");

        handover.confirm();
        Claim claim = claimService.getClaimById(handover.getClaimId());
        if (claim != null) {
            claim.updateClaimStatus(ClaimStatus.COMPLETED, "Item physically handed over.");
            claimService.getItemRepository().getItemById(claim.getItemId()).setStatus(ItemStatus.CLAIMED);
        }
        if (notificationService != null) {
            notificationService.sendNotification(handover.getOwnerId(),
                    "Handover #" + handoverId + " confirmed. Item returned to you successfully!");
        }
        System.out.println("Handover #" + handoverId + " confirmed successfully.");
    }

    public ArrayList<Handover> getHandoversByFinder(int finderId) { return handoverRepository.getHandoversByFinderId(finderId); }
    public ArrayList<Handover> getHandoversByOwner(int ownerId) { return handoverRepository.getHandoversByOwnerId(ownerId); }
    public ArrayList<Handover> getAllHandovers() { return handoverRepository.getAllHandovers(); }
}

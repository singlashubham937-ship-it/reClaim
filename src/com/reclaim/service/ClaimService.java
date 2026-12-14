package com.reclaim.service;

import com.reclaim.enums.ClaimStatus;
import com.reclaim.enums.ItemStatus;
import com.reclaim.exception.DuplicateClaimException;
import com.reclaim.exception.ItemNotFoundException;
import com.reclaim.model.Claim;
import com.reclaim.model.Item;
import com.reclaim.model.OwnershipProof;
import com.reclaim.repository.ClaimRepository;
import com.reclaim.repository.ItemRepository;
import com.reclaim.util.IdGenerator;
import java.util.ArrayList;

public class ClaimService {
    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private NotificationService notificationService;

    public ClaimService(ClaimRepository claimRepository, ItemRepository itemRepository) {
        if (claimRepository == null) throw new IllegalArgumentException("ClaimRepository cannot be null.");
        if (itemRepository == null) throw new IllegalArgumentException("ItemRepository cannot be null.");
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
    }

    public ClaimService(ClaimRepository claimRepository, ItemRepository itemRepository, NotificationService notificationService) {
        this(claimRepository, itemRepository);
        this.notificationService = notificationService;
    }

    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public Claim submitClaim(int itemId, int studentId, OwnershipProof ownershipProof) {
        Item item = itemRepository.getItemById(itemId);
        if (item == null) throw new ItemNotFoundException("Item with ID " + itemId + " does not exist.");

        if (checkDuplicateClaim(itemId, studentId))
            throw new DuplicateClaimException("Student " + studentId + " already has an active claim on item " + itemId + ".");

        if (item.getStatus() != ItemStatus.AVAILABLE)
            throw new IllegalStateException("Item " + itemId + " is not available. Status: " + item.getStatus());

        if (ownershipProof == null || !ownershipProof.validateProof())
            throw new IllegalArgumentException("Ownership proof is null or incomplete.");

        int claimId = IdGenerator.nextClaimId();
        Claim claim = new Claim(claimId, itemId, studentId, item.getFinderId(), ownershipProof);
        item.setStatus(ItemStatus.CLAIM_PENDING);
        itemRepository.updateItemStatus(itemId, ItemStatus.CLAIM_PENDING);
        claimRepository.addClaim(claim);

        if (notificationService != null) {
            notificationService.sendNotification(studentId,
                    "Claim #" + claimId + " submitted for item '" + item.getName() + "' (ID: " + itemId + ").");
            if (item.getFinderId() > 0)
                notificationService.sendNotification(item.getFinderId(),
                        "A new claim has been submitted for your item '" + item.getName() + "' (ID: " + itemId + ").");
        }
        System.out.println("Claim #" + claim.getClaimId() + " submitted successfully.");
        return claim;
    }

    public boolean checkDuplicateClaim(int itemId, int studentId) {
        for (Claim claim : claimRepository.getAllClaims()) {
            if (claim.getItemId() == itemId && claim.getStudentId() == studentId
                    && (claim.getClaimStatus() == ClaimStatus.PENDING || claim.getClaimStatus() == ClaimStatus.APPROVED))
                return true;
        }
        return false;
    }

    public Claim approveClaim(int claimId, int verifierId, String remarks) {
        Claim claim = claimRepository.getClaimById(claimId);
        if (claim == null) throw new ItemNotFoundException("Claim #" + claimId + " not found.");
        claim.updateClaimStatus(ClaimStatus.APPROVED, remarks);
        claimRepository.updateClaim(claim);
        if (notificationService != null) {
            notificationService.sendNotification(claim.getStudentId(),
                    "Your claim #" + claimId + " has been APPROVED. " + (remarks != null ? remarks : ""));
        }
        System.out.println("Claim #" + claimId + " approved.");
        return claim;
    }

    public Claim rejectClaim(int claimId, int verifierId, String remarks) {
        Claim claim = claimRepository.getClaimById(claimId);
        if (claim == null) throw new ItemNotFoundException("Claim #" + claimId + " not found.");
        Item item = itemRepository.getItemById(claim.getItemId());
        claim.updateClaimStatus(ClaimStatus.REJECTED, remarks);
        claimRepository.updateClaim(claim);
        if (item != null) {
            item.setStatus(ItemStatus.AVAILABLE);
            itemRepository.updateItemStatus(claim.getItemId(), ItemStatus.AVAILABLE);
        }
        if (notificationService != null) {
            notificationService.sendNotification(claim.getStudentId(),
                    "Your claim #" + claimId + " has been REJECTED. " + (remarks != null ? remarks : ""));
        }
        System.out.println("Claim #" + claimId + " rejected.");
        return claim;
    }

    public ArrayList<Claim> viewStudentClaims(int studentId) { return claimRepository.getClaimsByStudentId(studentId); }
    public ArrayList<Claim> getClaimsForFinder(int finderId) { return claimRepository.getClaimsByFinderId(finderId); }
    public ArrayList<Claim> getAllClaims() { return claimRepository.getAllClaims(); }
    public Claim getClaimById(int claimId) { return claimRepository.getClaimById(claimId); }
    public ClaimRepository getClaimRepository() { return claimRepository; }
    public ItemRepository getItemRepository() { return itemRepository; }
}

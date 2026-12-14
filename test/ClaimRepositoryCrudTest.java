
package test;

import com.reclaim.model.Claim;
import com.reclaim.model.OwnershipProof;
import com.reclaim.repository.ClaimRepository;

public class ClaimRepositoryCrudTest {

    public static void main(String[] args) {

        ClaimRepository repository = new ClaimRepository();

        OwnershipProof proof = new OwnershipProof(
                "Black",
                "Nike",
                "Small scratch on the side",
                "Purchased last year"
        );

        Claim claim = new Claim(101, 201, 301, proof);

        // Test CREATE
        if (!repository.addClaim(claim)) {
            throw new AssertionError("Claim creation failed");
        }

        // Test READ
        if (repository.findClaimById(101) == null) {
            throw new AssertionError("Claim retrieval failed");
        }

        // Test DELETE
        if (!repository.deleteClaim(101)) {
            throw new AssertionError("Claim deletion failed");
        }

        // Verify deletion
        if (repository.findClaimById(101) != null) {
            throw new AssertionError("Claim still exists after deletion");
        }

        // Test deletion of a non-existing claim
        if (repository.deleteClaim(999)) {
            throw new AssertionError("Invalid claim deletion should fail");
        }

        System.out.println("All ClaimRepository CRUD tests passed!");
    }
}

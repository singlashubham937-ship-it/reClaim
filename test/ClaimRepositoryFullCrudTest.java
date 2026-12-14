
package test;

import com.reclaim.enums.ClaimStatus;
import com.reclaim.model.Claim;
import com.reclaim.model.OwnershipProof;
import com.reclaim.repository.ClaimRepository;

public class ClaimRepositoryFullCrudTest {

    public static void main(String[] args) {

        ClaimRepository repository = new ClaimRepository();

        OwnershipProof proof = new OwnershipProof(
                "Blue",
                "Samsung",
                "Small scratch near the camera",
                "Purchased recently"
        );

        Claim claim = new Claim(101, 201, 301, proof);

        // CREATE
        assertTrue(repository.addClaim(claim), "CREATE failed");

        // Prevent duplicate claim
        assertFalse(repository.addClaim(claim), "Duplicate claim accepted");

        // READ
        assertTrue(repository.findClaimById(101) != null, "READ failed");
        assertTrue(repository.size() == 1, "Incorrect repository size");

        // UPDATE
        assertTrue(
                repository.updateClaimStatus(
                        101,
                        ClaimStatus.APPROVED,
                        "Ownership verified"
                ),
                "UPDATE failed"
        );

        assertTrue(
                repository.findClaimById(101).getClaimStatus()
                        == ClaimStatus.APPROVED,
                "Claim status was not updated"
        );

        // DELETE
        assertTrue(repository.deleteClaim(101), "DELETE failed");
        assertTrue(repository.findClaimById(101) == null,
                "Claim was not deleted");

        assertFalse(repository.deleteClaim(999),
                "Non-existing claim should not be deleted");

        System.out.println("All CRUD operations passed successfully!");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }
}

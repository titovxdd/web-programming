package org.example.service;
import jakarta.enterprise.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.model.entity.*;
import org.example.model.entity.exceptions.IdempotencyConflictException;
import org.example.model.entity.exceptions.ValidationException;
import org.example.model.entity.exceptions.ValidationException.Field;


import java.util.ArrayList;
import java.util.UUID;

@ApplicationScoped
public class AreaCheckService {
    @Inject AreaVersionService areaVersionService;
    @Inject PointResultRepository resultRepository;
    @Inject IdempotencyRepository idempotencyRepository;

    @Transactional
    public ArrayList<PointResult> check(ArrayList<Point> points, User user, String idempotencyKey) throws ValidationException {

        String hash = ;

        if (idempotencyKey != null) {
            var existing = idempotencyRepository.findByUserAndKey(user.getId(), idempotencyKey);
            if (existing != null) {
                if (!existing.getRequestHash().equals(hash)) {
                    throw new IdempotencyConflictException("Key reused with different payload");
                }
                return resultRepository.findByBatchId(existing.getBatchId());
            }
        }

        AreaVersion areaVersion = areaVersionService.getCurrent();
        ArrayList<PointResult> results = new ArrayList<>();
        for (Point p : points) validate(p);

        String batchId = UUID.randomUUID().toString();
        for (Point p : points) {
            results.add(new PointResult(p.x, p.y, p.r, isHit(p, areaVersion), user, areaVersion, batchId));
        }
        resultRepository.saveAll(results);

        if (idempotencyKey != null) {
            idempotencyRepository.save(new IdempotencyRecord(user, idempotencyKey, hash, batchId));
        }
        return results;
    }

    private boolean validate(Point point) throws ValidationException {
        if ((point.x >= 2) || (point.x<= -2)){
            throw new ValidationException(Field.X, "wrong x");
        } else if ((point.y >= 5) || (point.y <= -3)) {
            throw new ValidationException(Field.Y, "wrong y");
        } else {
            return true;
        }
    }

    private boolean isHit(Point point, AreaVersion areaVersion) {
        float dx = point.x - areaVersion.getX_offset();
        float dy = point.y - areaVersion.getY_offset();
        double angle = Math.toRadians(areaVersion.getRotation());
        double x = dx*Math.cos(angle) + dy*Math.sin(angle);
        double y = -1*dx*Math.sin(angle) + dy*Math.cos(angle);

        boolean inRect = (x <= (double) (point.r) /2) && x >= 0 && y >= 0 && y <= point.r;
        boolean inCircle = x <= 0 && x >= -1* (double) (point.r)/2 && y >= 0 && y <= (double) (point.r)/2 && x * x + y * y <= (double) point.r/2 * point.r/2;
        boolean inTriangle = x >= 0 && y <= 0 && (x - y) <= (double) point.r/2;

        return inCircle || inRect || inTriangle;
    }

    //Сохранять еще

}

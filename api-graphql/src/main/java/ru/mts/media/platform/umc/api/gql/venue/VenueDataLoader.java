package ru.mts.media.platform.umc.api.gql.venue;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsDataLoader;
import lombok.AllArgsConstructor;
import org.dataloader.BatchLoader;
import ru.mts.media.platform.umc.domain.gql.types.Venue;
import ru.mts.media.platform.umc.domain.venue.VenueSot;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


@DgsComponent
@AllArgsConstructor
public class VenueDataLoader {
    private final VenueSot sot;

    @DgsDataLoader(name = "venues")
    public BatchLoader<String, Venue> venueBatchLoader() {
        return ids -> CompletableFuture.supplyAsync(() -> {
            Map<String, Venue> venueMap = sot.getVenuesByReferenceIds(ids);
            return ids.stream()
                    .map(venueMap::get)
                    .collect(Collectors.toList());
        });
    }
}

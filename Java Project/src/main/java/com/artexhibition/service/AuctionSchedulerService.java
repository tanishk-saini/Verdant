package com.artexhibition.service;

import com.artexhibition.model.Auction;
import com.artexhibition.model.AuctionStatus;
import com.artexhibition.repository.AuctionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuctionSchedulerService {

    private final AuctionRepository auctionRepository;
    private final AuctionService auctionService;
    private final ExhibitionService exhibitionService;

    public AuctionSchedulerService(
            AuctionRepository auctionRepository,
            AuctionService auctionService,
            ExhibitionService exhibitionService
    ) {
        this.auctionRepository = auctionRepository;
        this.auctionService = auctionService;
        this.exhibitionService = exhibitionService;
    }

    @Scheduled(fixedRate = 15000)
    @Transactional
    public void processScheduledAuctionsAndExhibitions() {
        LocalDateTime now = LocalDateTime.now();

        // 1. Activate scheduled auctions whose start time has arrived
        List<Auction> readyToStart = auctionRepository.findAuctionsDueToStart(now);
        for (Auction a : readyToStart) {
            a.setStatus(AuctionStatus.ACTIVE);
            auctionRepository.save(a);
        }

        // 2. Settle active auctions whose end time has passed
        List<Auction> dueForClosure = auctionRepository.findAuctionsDueForClosure(now);
        for (Auction a : dueForClosure) {
            auctionService.settleSingleAuction(a);
        }

        // 3. Update virtual exhibition statuses based on dates
        exhibitionService.autoUpdateExhibitionStatuses();
    }
}

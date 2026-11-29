package ru.drodionichev.service;

import ru.drodionichev.storage.LinkStorage;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LinkCleanupScheduler {
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final LinkStorage storage;

    public LinkCleanupScheduler(LinkStorage storage) {
        this.storage = storage;
    }

    public void start(){
        scheduler.scheduleAtFixedRate(storage::removeExpiredLinks, 0, 1, TimeUnit.MINUTES);
    }

    public void stop(){
        scheduler.shutdown();
    }




}

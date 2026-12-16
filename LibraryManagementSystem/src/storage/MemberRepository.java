package storage;

import model.Member;
import model.enums.MembershipStatus;
import util.IDGenerator;
import util.ValidationUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for managing persistent Member records in
 * library_data/members.dat.
 */
public class MemberRepository implements IRepository<Member, String> {

    public static final String FILE_NAME = "members.dat";

    private final Map<String, Member> cache = new ConcurrentHashMap<>();

    public MemberRepository() {
        reload();
    }

    @Override
    public synchronized void reload() {
        cache.clear();
        List<Member> loaded = FileStorage.readList(FILE_NAME);
        for (Member member : loaded) {
            if (member != null && !ValidationUtil.isNullOrBlank(member.getMemberId())) {
                cache.put(member.getMemberId(), member);
                IDGenerator.syncMemberId(member.getMemberId());
            }
        }
    }

    private synchronized boolean flushToDisk() {
        return FileStorage.writeList(FILE_NAME, new ArrayList<>(cache.values()));
    }

    @Override
    public synchronized boolean save(Member member) {
        if (member == null || ValidationUtil.isNullOrBlank(member.getMemberId())) {
            return false;
        }
        cache.put(member.getMemberId(), member);
        return flushToDisk();
    }

    @Override
    public Optional<Member> findById(String memberId) {
        if (ValidationUtil.isNullOrBlank(memberId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(cache.get(memberId.trim()));
    }

    @Override
    public List<Member> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(cache.values()));
    }

    @Override
    public synchronized boolean update(Member member) {
        if (member == null || !cache.containsKey(member.getMemberId())) {
            return false;
        }
        cache.put(member.getMemberId(), member);
        return flushToDisk();
    }

    @Override
    public synchronized boolean deleteById(String memberId) {
        if (ValidationUtil.isNullOrBlank(memberId) || !cache.containsKey(memberId.trim())) {
            return false;
        }
        cache.remove(memberId.trim());
        return flushToDisk();
    }

    @Override
    public boolean existsById(String memberId) {
        return !ValidationUtil.isNullOrBlank(memberId) && cache.containsKey(memberId.trim());
    }

    @Override
    public int count() {
        return cache.size();
    }

    // --- Specialized Member Domain Queries ---

    public Optional<Member> findByEmail(String email) {
        if (ValidationUtil.isNullOrBlank(email)) {
            return Optional.empty();
        }
        String clean = email.trim().toLowerCase();
        return cache.values().stream()
                .filter(m -> m.getEmail().trim().equalsIgnoreCase(clean))
                .findFirst();
    }

    public boolean isEmailDuplicate(String email, String excludeMemberId) {
        if (ValidationUtil.isNullOrBlank(email)) {
            return false;
        }
        String clean = email.trim().toLowerCase();
        return cache.values().stream()
                .filter(m -> !m.getMemberId().equalsIgnoreCase(excludeMemberId))
                .anyMatch(m -> m.getEmail().trim().equalsIgnoreCase(clean));
    }

    public List<Member> findByStatus(MembershipStatus status) {
        return cache.values().stream()
                .filter(m -> m.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Member> findActiveMembers() {
        return findByStatus(MembershipStatus.ACTIVE);
    }
}
package library.service;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import library.model.Member;
public class MemberRegistry {
    private final Map<String, Member> members = new LinkedHashMap<>();
    public void register(Member member) {
        Objects.requireNonNull(member, "member");
        if (members.putIfAbsent(member.getMemberNumber(), member) != null)
            throw new IllegalArgumentException("Duplicate member number: " + member.getMemberNumber());
    }
    public Member find(String memberNumber) {
        Member member = members.get(memberNumber);
        if (member == null) throw new IllegalArgumentException("Unknown member: " + memberNumber);
        return member;
    }
}

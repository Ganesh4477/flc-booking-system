package com.flc.repository;

import com.flc.model.Member;

public class MemberRepository extends InMemoryRepository<Member> {
    public MemberRepository() {
        super(Member::getId);
    }
}

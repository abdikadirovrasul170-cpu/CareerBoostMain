package kz.careerboost.model;

import jakarta.persistence.*;

@Entity
@Table(name = "resumes")
public class Resume {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    private String fullName;
    private String email;
    @Column(length = 3000)
    private String summary;
    @Column(length = 3000)
    private String skills;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUser owner;

    protected Resume() {}
    public Resume(String title, String fullName, String email, String summary, String skills, AppUser owner) {
        this.title=title; this.fullName=fullName; this.email=email;
        this.summary=summary; this.skills=skills; this.owner=owner;
    }
    public Long getId(){return id;}
    public String getTitle(){return title;}
    public String getFullName(){return fullName;}
    public String getEmail(){return email;}
    public String getSummary(){return summary;}
    public String getSkills(){return skills;}
    public AppUser getOwner(){return owner;}
    public void setId(Long id){this.id=id;}
    public void setTitle(String v){this.title=v;}
    public void setFullName(String v){this.fullName=v;}
    public void setEmail(String v){this.email=v;}
    public void setSummary(String v){this.summary=v;}
    public void setSkills(String v){this.skills=v;}
    public void setOwner(AppUser v){this.owner=v;}
}

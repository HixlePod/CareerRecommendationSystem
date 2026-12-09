/*
name: Ashley Hare
student id: 2507030
*/
package careersystem.DataObjects;

import java.util.ArrayList;
import java.util.List;

// Recommends most suitable career based on skills they have or don't have
public class Recommendation {
    private final Career career;
    private final int score;

    // Stores skills the student has and skills they need to improve
    private final List<CareerSkill> matchedSkills;
    private final List<CareerSkill> skillGaps;
    // Stores resources for the skills the students need to improve
    private final List<LearningResource> resources;

    // Creates recommendation with its details
    public Recommendation(Career career, int score, List<CareerSkill> matchedSkills,
                          List<CareerSkill> skillGaps, List<LearningResource> resources) {
        this.career = career;
        this.score = score;
        this.matchedSkills = matchedSkills;
        this.skillGaps = skillGaps;
        this.resources = resources;
    }
    // Returns recommended career
    public Career getCareer() { return career; }
    // Returns recommended score
    public int getScore() { return score; }
    // Return copy of matched skills, skill gaps and learning resourcces
    public List<CareerSkill> getMatchedSkills() { return new ArrayList<>(matchedSkills); }
    public List<CareerSkill> getSkillGaps() { return new ArrayList<>(skillGaps); }
    public List<LearningResource> getResources() { return new ArrayList<>(resources); }
}
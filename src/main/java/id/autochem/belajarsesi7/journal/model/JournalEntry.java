package id.autochem.belajarsesi7.journal.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * Project : belajar-sesi7
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 27/11/26
 * Time: 20.33
 */
@Entity
@Table(name = "journal_entry")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String number;

    @Column(name = "entry_date", nullable = false)
    private LocalDate date;

    @Column(length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JournalStatus status = JournalStatus.DRAFT;

    @Column(name = "approved_by", length = 50)
    private String approvedBy;

    @Column(name = "posted_by", length = 50)
    private String postedBy;

    @Column(name = "posted_at")
    private Instant postedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "journal", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<JournalLine> lines = new ArrayList<>();

    public static JournalEntry draft(String number, LocalDate date) {
        return draft(number, date, null);
    }

    public static JournalEntry draft(String number, LocalDate date, String description) {
        JournalEntry j = new JournalEntry();
        j.number = number;
        j.date = date;
        j.description = description;
        return j;
    }

    public JournalEntry addLine(JournalLine line) {
        line.attachTo(this);
        lines.add(line);
        return this;
    }

    public List<JournalLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public BigDecimal totalDebit() {
        return lines.stream().map(JournalLine::getDebit).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalCredit() {
        return lines.stream().map(JournalLine::getCredit).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Aturan inti double-entry: total debit = total kredit dan nilainya lebih dari nol.
     * Pembandingan memakai compareTo sehingga 100.50 dan 100.5 dianggap sama.
     */
    public boolean isBalanced() {
        BigDecimal debit = totalDebit();
        return debit.signum() > 0 && debit.compareTo(totalCredit()) == 0;
    }

    public void approve(String user) {
        if (status != JournalStatus.DRAFT) {
            throw new IllegalStateException("Hanya jurnal DRAFT yang dapat di-approve, status saat ini " + status);
        }
        this.status = JournalStatus.APPROVED;
        this.approvedBy = user;
    }

    public void markPosted(String user) {
        if (status != JournalStatus.APPROVED) {
            throw new IllegalStateException("Hanya jurnal APPROVED yang dapat diposting, status saat ini " + status);
        }
        this.status = JournalStatus.POSTED;
        this.postedBy = user;
        this.postedAt = Instant.now();
    }

    public boolean isPosted() {
        return status == JournalStatus.POSTED;
    }
}

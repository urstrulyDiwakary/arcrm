package com.arcrm.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Table(name = "call_record_data")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CallRecordDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotBlank
    @Column(name = "username", length = 100)
    private String callerName;

    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "start_time")
    private LocalDateTime startTime;

    @NotBlank
    @Column(name = "contact_name", length = 100)
    private String contactName;

    @NotNull
    @Column(name = "contact_phone_number")
    private Long contactPhoneNumber;

	@Column(name = "call_type", nullable = false)
	private String callType;

    @NotNull
    @Column(name = "call_duration")
    private Long callDuration;

    @Column(name = "feedback", length = 500)
    private String feedback;

    @Column(name = "notes", length = 1000)
    private String notes;

    @NotNull
    @Column(name = "user_phone_no")
    private Long callerPhoneNo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "lead", length = 100)
    private String lead;

    @NotNull
    @Column(name = "answered")
    private Boolean answered;

    @NotNull
    @Column(name = "un_answered")
    private Boolean unanswered;

    @Column(name = "size")
    private Integer size;

    @Column(name = "call_status")
    private String callStatus;

    @OneToOne
    @JoinColumn(name = "call_record_file_id", referencedColumnName = "id")
    private CallRecordFile callRecordFile;

}


/**
 * Deletes a template by its ID.
 *
 * Endpoint: `DELETE /api/template/delete/{id}`
 *
 * Path Variables:
 * - `id` (required): The ID of the template to delete.
 *
 * Logic:
 * - Checks if the template with the specified ID exists using the `TemplateService.getTemplate` method.
 * - If the template exists and is deletable (`isDeleteable` is `true`), deletes it using the `TemplateService.deleteTemplate` method.
 * - If the template does not exist, returns a `404 Not Found` response.
 * - If the template is not deletable, throws an exception.
 *
 * Returns:
 * - `200 OK`: A success message indicating that the template was deleted successfully.
 * - `404 Not Found`: If the template with the specified ID does not exist.
 * - `400 Bad Request`: If the template is not deletable.
 *
 * Example Request:
 * ```
 * DELETE /api/template/delete/1
 * ```
 *
 * Example Response:
 * ```
 * Template deleted successfully
 * ```
 *//**
 * Deletes a template by its ID.
 *
 * Endpoint: `DELETE /api/template/delete/{id}`
 *
 * Path Variables:
 * - `id` (required): The ID of the template to delete.
 *
 * Logic:
 * - Checks if the template with the specified ID exists using the `TemplateService.getTemplate` method.
 * - If the template exists and is deletable (`isDeleteable` is `true`), deletes it using the `TemplateService.deleteTemplate` method.
 * - If the template does not exist, returns a `404 Not Found` response.
 * - If the template is not deletable, throws an exception.
 *
 * Returns:
 * - `200 OK`: A success message indicating that the template was deleted successfully.
 * - `404 Not Found`: If the template with the specified ID does not exist.
 * - `400 Bad Request`: If the template is not deletable.
 *
 * Example Request:
 * ```
 * DELETE /api/template/delete/1
 * ```
 *
 * Example Response:
 * ```
 * Template deleted successfully
 * ```
 */
/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { JsonNode } from './JsonNode';
import {
    JsonNodeFromJSON,
    JsonNodeFromJSONTyped,
    JsonNodeToJSON,
    JsonNodeToJSONTyped,
} from './JsonNode';

export interface ProvisioningResponse {

    currentStep?: number;

    errorMessage?: string;

    id?: number;

    payload?: JsonNode;

    processedAt?: Date;

    processedByAdminId?: number;

    requestType?: ProvisioningResponseRequestTypeEnum;

    requestedByAdminId?: number;

    status?: ProvisioningResponseStatusEnum;

    tenantCode?: string;

    tenantName?: string;

    totalSteps?: number;
}

export const ProvisioningResponseRequestTypeEnum = {
    CreateTenant: 'create_tenant',
    DeleteTenant: 'delete_tenant',
    ResizeStorage: 'resize_storage',
    ChangePlan: 'change_plan',
    PurgeData: 'purge_data',
    ToggleStatus: 'toggle_status'
} as const;
export type ProvisioningResponseRequestTypeEnum = typeof ProvisioningResponseRequestTypeEnum[keyof typeof ProvisioningResponseRequestTypeEnum];

export const ProvisioningResponseStatusEnum = {
    Pending: 'pending',
    Approved: 'approved',
    Rejected: 'rejected',
    InProgress: 'in_progress',
    Triggered: 'triggered',
    Completed: 'completed',
    Failed: 'failed'
} as const;
export type ProvisioningResponseStatusEnum = typeof ProvisioningResponseStatusEnum[keyof typeof ProvisioningResponseStatusEnum];

export function instanceOfProvisioningResponse(value: object): value is ProvisioningResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function ProvisioningResponseFromJSON(json: any): ProvisioningResponse {
    return ProvisioningResponseFromJSONTyped(json, false);
}

export function ProvisioningResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): ProvisioningResponse {
    if (json == null) {
        return json;
    }
    return {

        'currentStep': json['currentStep'] == null ? undefined : json['currentStep'],
        'errorMessage': json['errorMessage'] == null ? undefined : json['errorMessage'],
        'id': json['id'] == null ? undefined : json['id'],
        'payload': json['payload'] == null ? undefined : JsonNodeFromJSON(json['payload']),
        'processedAt': json['processedAt'] == null ? undefined : (new Date(json['processedAt'])),
        'processedByAdminId': json['processedByAdminId'] == null ? undefined : json['processedByAdminId'],
        'requestType': json['requestType'] == null ? undefined : json['requestType'],
        'requestedByAdminId': json['requestedByAdminId'] == null ? undefined : json['requestedByAdminId'],
        'status': json['status'] == null ? undefined : json['status'],
        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
        'tenantName': json['tenantName'] == null ? undefined : json['tenantName'],
        'totalSteps': json['totalSteps'] == null ? undefined : json['totalSteps'],
    };
}

export function ProvisioningResponseToJSON(json: any): ProvisioningResponse {
    return ProvisioningResponseToJSONTyped(json, false);
}

export function ProvisioningResponseToJSONTyped(value?: ProvisioningResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'currentStep': value['currentStep'],
        'errorMessage': value['errorMessage'],
        'id': value['id'],
        'payload': JsonNodeToJSON(value['payload']),
        'processedAt': value['processedAt'] == null ? value['processedAt'] : value['processedAt'].toISOString(),
        'processedByAdminId': value['processedByAdminId'],
        'requestType': value['requestType'],
        'requestedByAdminId': value['requestedByAdminId'],
        'status': value['status'],
        'tenantCode': value['tenantCode'],
        'tenantName': value['tenantName'],
        'totalSteps': value['totalSteps'],
    };
}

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

export interface CreateProvisioningRequest {

    payload?: JsonNode;

    requestType: CreateProvisioningRequestRequestTypeEnum;

    requestedByAdminId: number;

    tenantCode: string;

    tenantName: string;
}

export const CreateProvisioningRequestRequestTypeEnum = {
    CreateTenant: 'create_tenant',
    ResizeStorage: 'resize_storage',
    ChangePlan: 'change_plan',
    PurgeData: 'purge_data',
    ToggleStatus: 'toggle_status'
} as const;
export type CreateProvisioningRequestRequestTypeEnum = typeof CreateProvisioningRequestRequestTypeEnum[keyof typeof CreateProvisioningRequestRequestTypeEnum];

export function instanceOfCreateProvisioningRequest(value: object): value is CreateProvisioningRequest {
    const v = value as Record<string, unknown>;
    if (!('requestType' in value) || v['requestType'] === undefined) return false;
    if (!('requestedByAdminId' in value) || v['requestedByAdminId'] === undefined) return false;
    if (!('tenantCode' in value) || v['tenantCode'] === undefined) return false;
    if (!('tenantName' in value) || v['tenantName'] === undefined) return false;
    return true;
}

export function CreateProvisioningRequestFromJSON(json: any): CreateProvisioningRequest {
    return CreateProvisioningRequestFromJSONTyped(json, false);
}

export function CreateProvisioningRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): CreateProvisioningRequest {
    if (json == null) {
        return json;
    }
    return {

        'payload': json['payload'] == null ? undefined : JsonNodeFromJSON(json['payload']),
        'requestType': json['requestType'],
        'requestedByAdminId': json['requestedByAdminId'],
        'tenantCode': json['tenantCode'],
        'tenantName': json['tenantName'],
    };
}

export function CreateProvisioningRequestToJSON(json: any): CreateProvisioningRequest {
    return CreateProvisioningRequestToJSONTyped(json, false);
}

export function CreateProvisioningRequestToJSONTyped(value?: CreateProvisioningRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'payload': JsonNodeToJSON(value['payload']),
        'requestType': value['requestType'],
        'requestedByAdminId': value['requestedByAdminId'],
        'tenantCode': value['tenantCode'],
        'tenantName': value['tenantName'],
    };
}

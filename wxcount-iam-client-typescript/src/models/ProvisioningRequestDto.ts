/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface ProvisioningRequestDto {

    currentStep?: number;

    requestId?: number;

    requestType?: string;

    status?: string;

    tenantCode?: string;

    updatedAt?: Date;
}

export function instanceOfProvisioningRequestDto(value: object): value is ProvisioningRequestDto {
    const v = value as Record<string, unknown>;
    return true;
}

export function ProvisioningRequestDtoFromJSON(json: any): ProvisioningRequestDto {
    return ProvisioningRequestDtoFromJSONTyped(json, false);
}

export function ProvisioningRequestDtoFromJSONTyped(json: any, ignoreDiscriminator: boolean): ProvisioningRequestDto {
    if (json == null) {
        return json;
    }
    return {

        'currentStep': json['currentStep'] == null ? undefined : json['currentStep'],
        'requestId': json['requestId'] == null ? undefined : json['requestId'],
        'requestType': json['requestType'] == null ? undefined : json['requestType'],
        'status': json['status'] == null ? undefined : json['status'],
        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
        'updatedAt': json['updatedAt'] == null ? undefined : (new Date(json['updatedAt'])),
    };
}

export function ProvisioningRequestDtoToJSON(json: any): ProvisioningRequestDto {
    return ProvisioningRequestDtoToJSONTyped(json, false);
}

export function ProvisioningRequestDtoToJSONTyped(value?: ProvisioningRequestDto | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'currentStep': value['currentStep'],
        'requestId': value['requestId'],
        'requestType': value['requestType'],
        'status': value['status'],
        'tenantCode': value['tenantCode'],
        'updatedAt': value['updatedAt'] == null ? value['updatedAt'] : value['updatedAt'].toISOString(),
    };
}

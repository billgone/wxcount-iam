/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface UpdateUserStatusRequest {

    status?: UpdateUserStatusRequestStatusEnum;
}

export const UpdateUserStatusRequestStatusEnum = {
    Active: 'active',
    Inactive: 'inactive'
} as const;
export type UpdateUserStatusRequestStatusEnum = typeof UpdateUserStatusRequestStatusEnum[keyof typeof UpdateUserStatusRequestStatusEnum];

export function instanceOfUpdateUserStatusRequest(value: object): value is UpdateUserStatusRequest {
    const v = value as Record<string, unknown>;
    return true;
}

export function UpdateUserStatusRequestFromJSON(json: any): UpdateUserStatusRequest {
    return UpdateUserStatusRequestFromJSONTyped(json, false);
}

export function UpdateUserStatusRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): UpdateUserStatusRequest {
    if (json == null) {
        return json;
    }
    return {

        'status': json['status'] == null ? undefined : json['status'],
    };
}

export function UpdateUserStatusRequestToJSON(json: any): UpdateUserStatusRequest {
    return UpdateUserStatusRequestToJSONTyped(json, false);
}

export function UpdateUserStatusRequestToJSONTyped(value?: UpdateUserStatusRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'status': value['status'],
    };
}

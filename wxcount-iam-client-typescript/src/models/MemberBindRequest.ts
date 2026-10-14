/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface MemberBindRequest {

    isPrimary?: boolean;

    positionId?: string;

    userId: string;
}

export function instanceOfMemberBindRequest(value: object): value is MemberBindRequest {
    const v = value as Record<string, unknown>;
    if (!('userId' in value) || v['userId'] === undefined) return false;
    return true;
}

export function MemberBindRequestFromJSON(json: any): MemberBindRequest {
    return MemberBindRequestFromJSONTyped(json, false);
}

export function MemberBindRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): MemberBindRequest {
    if (json == null) {
        return json;
    }
    return {

        'isPrimary': json['isPrimary'] == null ? undefined : json['isPrimary'],
        'positionId': json['positionId'] == null ? undefined : json['positionId'],
        'userId': json['userId'],
    };
}

export function MemberBindRequestToJSON(json: any): MemberBindRequest {
    return MemberBindRequestToJSONTyped(json, false);
}

export function MemberBindRequestToJSONTyped(value?: MemberBindRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'isPrimary': value['isPrimary'],
        'positionId': value['positionId'],
        'userId': value['userId'],
    };
}

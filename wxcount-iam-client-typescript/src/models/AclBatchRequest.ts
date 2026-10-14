/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';
import type { AclBatchOperation } from './AclBatchOperation';
import {
    AclBatchOperationFromJSON,
    AclBatchOperationFromJSONTyped,
    AclBatchOperationToJSON,
    AclBatchOperationToJSONTyped,
} from './AclBatchOperation';

export interface AclBatchRequest {

    operations: Array<AclBatchOperation>;
}

export function instanceOfAclBatchRequest(value: object): value is AclBatchRequest {
    const v = value as Record<string, unknown>;
    if (!('operations' in value) || v['operations'] === undefined) return false;
    return true;
}

export function AclBatchRequestFromJSON(json: any): AclBatchRequest {
    return AclBatchRequestFromJSONTyped(json, false);
}

export function AclBatchRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): AclBatchRequest {
    if (json == null) {
        return json;
    }
    return {

        'operations': ((json['operations'] as Array<any>).map(AclBatchOperationFromJSON)),
    };
}

export function AclBatchRequestToJSON(json: any): AclBatchRequest {
    return AclBatchRequestToJSONTyped(json, false);
}

export function AclBatchRequestToJSONTyped(value?: AclBatchRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'operations': ((value['operations'] as Array<any>).map(AclBatchOperationToJSON)),
    };
}
